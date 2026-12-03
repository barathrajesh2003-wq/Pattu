package com.example.data

import com.example.data.local.TrackDao
import com.example.data.local.TrackEntity
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.LanguageCategory
import com.example.data.model.Track
import com.example.data.remote.GitHubApiService
import com.example.data.remote.ItunesTrackDto
import com.example.data.remote.MusicApiService
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class MusicRepository(
    private val apiService: MusicApiService,
    private val gitHubApiService: GitHubApiService,
    private val trackDao: TrackDao
) {
    companion object {
        const val DEFAULT_REPO_OWNER = "barathrajesh2003-wq"
        const val DEFAULT_REPO_NAME = "SONG"
        private val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "wav", "ogg", "flac", "opus", "webm")
        private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp")
    }

    private val memoryCache = mutableMapOf<String, List<Track>>()
    private val repoTracksCache = mutableMapOf<String, List<Track>>()

    val downloadedTracksFlow: Flow<List<Track>> =
        trackDao.observeDownloadedTracks().map { list -> list.map(TrackEntity::toDomain) }

    val favoriteTracksFlow: Flow<List<Track>> =
        trackDao.observeFavoriteTracks().map { list -> list.map(TrackEntity::toDomain) }

    val savedTracksMapFlow: Flow<Map<String, Track>> =
        trackDao.observeAllSavedTracks().map { list ->
            list.associate { it.id to it.toDomain() }
        }

    suspend fun fetchGitHubRepoTracks(
        owner: String = DEFAULT_REPO_OWNER,
        repo: String = DEFAULT_REPO_NAME,
        forceRefresh: Boolean = false
    ): Result<List<Track>> = withContext(Dispatchers.IO) {
        val cleanOwner = owner.trim()
        val cleanRepo = repo.trim()
        val cacheKey = "$cleanOwner/$cleanRepo"

        if (!forceRefresh && repoTracksCache.containsKey(cacheKey)) {
            return@withContext Result.success(repoTracksCache[cacheKey].orEmpty())
        }

        runCatching {
            val repoInfo = try {
                gitHubApiService.getRepoInfo(cleanOwner, cleanRepo)
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    throw IllegalStateException(
                        "Repository $cacheKey not found or is private. Set it to Public on GitHub to stream songs."
                    )
                }
                throw e
            }

            val branch = repoInfo.defaultBranch.ifBlank { "main" }
            val treeResponse = gitHubApiService.getRepoTree(cleanOwner, cleanRepo, branch)
            val blobs = treeResponse.tree.filter { it.type == "blob" && it.path.isNotBlank() }

            val imageFiles = blobs.filter { node ->
                node.path.substringAfterLast('.', "").lowercase() in IMAGE_EXTENSIONS
            }
            val imageByStem = imageFiles.associateBy {
                it.path.substringBeforeLast('.').lowercase()
            }
            val folderCovers = imageFiles.groupBy {
                it.path.substringBeforeLast('/', "")
            }.mapValues { (_, imgs) -> imgs.first() }

            val audioTracks = blobs.mapNotNull { node ->
                val ext = node.path.substringAfterLast('.', "").lowercase()
                if (ext !in AUDIO_EXTENSIONS) return@mapNotNull null

                val fileNameWithExt = node.path.substringAfterLast('/')
                val rawName = fileNameWithExt.substringBeforeLast('.')
                    .replace('_', ' ')
                    .replace(Regex("\\s+"), " ")
                    .trim()

                val folder = node.path.substringBeforeLast('/', "")
                val (artist, title) = parseArtistAndTitle(rawName, folder, cacheKey)

                val matchedImage = imageByStem[node.path.substringBeforeLast('.').lowercase()]
                    ?: folderCovers[folder]
                    ?: imageFiles.firstOrNull()

                val rawAudioUrl = buildRawGitHubUrl(cleanOwner, cleanRepo, branch, node.path)
                val rawArtUrl = matchedImage?.let {
                    buildRawGitHubUrl(cleanOwner, cleanRepo, branch, it.path)
                } ?: ""

                val inferredLang = inferLanguageFromPathOrName(node.path)
                val safeTrackId = "gh_${cleanOwner}_${cleanRepo}_${node.path.hashCode().toUInt()}"

                Track(
                    id = safeTrackId,
                    title = title,
                    artist = artist,
                    album = if (folder.isNotBlank()) folder.substringAfterLast('/') else cleanRepo,
                    genre = ext.uppercase(),
                    language = inferredLang,
                    artworkUrl = rawArtUrl,
                    streamUrl = rawAudioUrl,
                    durationMs = 0L,
                    fileSizeBytes = node.size
                )
            }

            repoTracksCache[cacheKey] = audioTracks
            audioTracks
        }
    }

    suspend fun fetchTracksByLanguage(
        category: LanguageCategory,
        forceRefresh: Boolean = false
    ): Result<List<Track>> = withContext(Dispatchers.IO) {
        if (category == LanguageCategory.MY_REPO) {
            return@withContext fetchGitHubRepoTracks(forceRefresh = forceRefresh)
        }

        if (!forceRefresh && memoryCache.containsKey(category.id)) {
            return@withContext Result.success(memoryCache[category.id].orEmpty())
        }

        runCatching {
            val queries = category.discoveryQueries.take(3)
            val combined = coroutineScope {
                val repoDeferred = async {
                    fetchGitHubRepoTracks(forceRefresh = forceRefresh).getOrDefault(emptyList())
                }
                val itunesDeferred = queries.map { query ->
                    async {
                        runCatching {
                            apiService.searchTracks(
                                term = query,
                                limit = if (category == LanguageCategory.ALL) 10 else 15,
                                country = category.countryCode
                            ).results.mapNotNull { dto ->
                                val inferredLang = if (category == LanguageCategory.ALL) {
                                    inferLanguageFromQuery(query)
                                } else {
                                    category.englishLabel
                                }
                                dto.toTrackOrNull(inferredLang)
                            }
                        }.getOrDefault(emptyList())
                    }
                }

                val repoTracks = repoDeferred.await()
                val itunesTracks = itunesDeferred.awaitAll().flatten()

                val filteredRepo = if (category == LanguageCategory.ALL) {
                    repoTracks
                } else {
                    repoTracks.filter {
                        it.language.equals(category.englishLabel, ignoreCase = true)
                    }
                }
                (filteredRepo + itunesTracks).distinctBy { it.id }
            }

            if (combined.isEmpty()) {
                throw IllegalStateException("No playable tracks found. Check network connection.")
            }
            memoryCache[category.id] = combined
            combined
        }
    }

    suspend fun searchCatalog(query: String): Result<List<Track>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext Result.success(emptyList())

        runCatching {
            val repoMatches = repoTracksCache.values.flatten().filter { track ->
                track.title.contains(trimmed, ignoreCase = true) ||
                    track.artist.contains(trimmed, ignoreCase = true) ||
                    track.album.contains(trimmed, ignoreCase = true) ||
                    track.language.contains(trimmed, ignoreCase = true)
            }

            val remoteResults = runCatching {
                apiService.searchTracks(
                    term = trimmed,
                    limit = 30,
                    country = inferCountryFromQuery(trimmed)
                ).results.mapNotNull { dto ->
                    dto.toTrackOrNull(inferLanguageFromQuery(trimmed, dto.primaryGenreName))
                }
            }.getOrDefault(emptyList())

            (repoMatches + remoteResults).distinctBy { it.id }
        }
    }

    suspend fun toggleFavorite(track: Track) = withContext(Dispatchers.IO) {
        val existing = trackDao.getTrackById(track.id)
        if (existing != null) {
            val nextFav = !existing.isFavorite
            if (!nextFav && !existing.isDownloaded && !existing.isLocalImport) {
                trackDao.deleteTrackById(track.id)
            } else {
                trackDao.upsertTrack(existing.copy(isFavorite = nextFav))
            }
        } else {
            trackDao.upsertTrack(
                track.copy(isFavorite = true, downloadedAt = System.currentTimeMillis()).toEntity()
            )
        }
    }

    private fun buildRawGitHubUrl(owner: String, repo: String, branch: String, path: String): String {
        val encodedPath = path.split('/').joinToString("/") { segment ->
            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }
        return "https://raw.githubusercontent.com/$owner/$repo/$branch/$encodedPath"
    }

    private fun parseArtistAndTitle(rawName: String, folder: String, repoLabel: String): Pair<String, String> {
        val cleaned = rawName.replace(Regex("^\\d+[.\\s_-]+"), "").ifBlank { rawName }
        return if (cleaned.contains(" - ")) {
            val parts = cleaned.split(" - ", limit = 2)
            parts[0].trim().ifBlank { repoLabel } to parts[1].trim().ifBlank { cleaned }
        } else {
            val fallbackArtist = folder.substringAfterLast('/', "").ifBlank { repoLabel }
            fallbackArtist to cleaned
        }
    }

    private fun inferLanguageFromPathOrName(path: String): String {
        val lower = path.lowercase()
        return when {
            lower.contains("tamil") || lower.contains("anirudh") || lower.contains("rahman") ||
                lower.contains("ilaiyaraaja") || lower.contains("yuvan") -> "Tamil"
            lower.contains("hindi") || lower.contains("arijit") || lower.contains("bollywood") -> "Hindi"
            lower.contains("telugu") || lower.contains("tollywood") -> "Telugu"
            lower.contains("malayalam") || lower.contains("mollywood") -> "Malayalam"
            lower.contains("punjabi") -> "Punjabi"
            lower.contains("kpop") || lower.contains("korean") || lower.contains("bts") -> "K-Pop"
            lower.contains("spanish") || lower.contains("latin") -> "Spanish"
            lower.contains("english") -> "English"
            else -> "SONG Repo"
        }
    }

    private fun ItunesTrackDto.toTrackOrNull(languageLabel: String): Track? {
        val safeId = trackId?.toString() ?: return null
        val safePreview = previewUrl?.takeIf { it.isNotBlank() } ?: return null
        val safeTitle = trackName?.takeIf { it.isNotBlank() } ?: return null
        val safeArtist = artistName?.takeIf { it.isNotBlank() } ?: "Unknown Artist"
        val highResArtwork = artworkUrl100
            ?.replace("100x100bb", "600x600bb")
            ?.replace("100x100", "600x600")
            ?: ""

        return Track(
            id = "itunes_$safeId",
            title = safeTitle,
            artist = safeArtist,
            album = collectionName ?: "Single",
            genre = primaryGenreName ?: "Music",
            language = languageLabel,
            artworkUrl = highResArtwork,
            streamUrl = safePreview,
            durationMs = trackTimeMillis ?: 30_000L
        )
    }

    private fun inferCountryFromQuery(query: String): String {
        val lower = query.lowercase()
        return when {
            lower.contains("bts") || lower.contains("kpop") || lower.contains("blackpink") ||
                lower.contains("korean") || lower.contains("newjeans") -> "KR"
            lower.contains("bad bunny") || lower.contains("spanish") || lower.contains("latin") ||
                lower.contains("shakira") -> "ES"
            lower.contains("weeknd") || lower.contains("taylor") || lower.contains("billie") ||
                lower.contains("coldplay") || lower.contains("english") -> "US"
            else -> "IN"
        }
    }

    private fun inferLanguageFromQuery(query: String, genre: String? = null): String {
        val lower = query.lowercase()
        return when {
            lower.contains("tamil") || lower.contains("anirudh") || lower.contains("rahman") ||
                lower.contains("ilaiyaraaja") || lower.contains("yuvan") || lower.contains("harris") ||
                genre?.contains("Tamil", ignoreCase = true) == true -> "Tamil"
            lower.contains("hindi") || lower.contains("arijit") || lower.contains("bollywood") ||
                lower.contains("pritam") || lower.contains("shreya") ||
                genre?.contains("Bollywood", ignoreCase = true) == true -> "Hindi"
            lower.contains("telugu") || lower.contains("sid sriram") || lower.contains("devi sri") ||
                lower.contains("thaman") || genre?.contains("Telugu", ignoreCase = true) == true -> "Telugu"
            lower.contains("malayalam") || lower.contains("sushin") || lower.contains("hesham") ||
                lower.contains("vineeth") || genre?.contains("Malayalam", ignoreCase = true) == true -> "Malayalam"
            lower.contains("punjabi") || lower.contains("diljit") || lower.contains("dhillon") -> "Punjabi"
            lower.contains("bts") || lower.contains("blackpink") || lower.contains("kpop") ||
                lower.contains("korean") || lower.contains("newjeans") -> "K-Pop"
            lower.contains("spanish") || lower.contains("bad bunny") || lower.contains("rosalia") ||
                lower.contains("shakira") -> "Spanish"
            else -> "English"
        }
    }
}
