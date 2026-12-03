package com.example.data.offline

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.TrackDao
import com.example.data.local.toEntity
import com.example.data.model.DownloadStatus
import com.example.data.model.Track
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class OfflineDownloadManager(
    private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val trackDao: TrackDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadSemaphore = Semaphore(3)

    private val audioDir: File by lazy {
        File(context.filesDir, "offline_audio").apply { mkdirs() }
    }
    private val artworkDir: File by lazy {
        File(context.filesDir, "offline_art").apply { mkdirs() }
    }

    private val _downloadStates = MutableStateFlow<Map<String, DownloadStatus>>(emptyMap())
    val downloadStates: StateFlow<Map<String, DownloadStatus>> = _downloadStates.asStateFlow()

    fun downloadTrack(track: Track) {
        if (track.streamUrl.isBlank()) {
            _downloadStates.update { it + (track.id to DownloadStatus.Failed("No stream URL")) }
            return
        }
        if (_downloadStates.value[track.id] is DownloadStatus.Downloading) return

        scope.launch {
            downloadSemaphore.withPermit {
                val safeName = track.id.replace(Regex("[^A-Za-z0-9_-]"), "_")
                val rawExt = track.streamUrl.substringBefore('?')
                    .substringAfterLast('.', "m4a")
                    .lowercase()
                    .takeIf { it in setOf("mp3", "m4a", "aac", "wav", "ogg", "flac", "opus", "webm") }
                    ?: "m4a"
                val finalAudioFile = File(audioDir, "$safeName.$rawExt")
                val tempAudioFile = File(audioDir, "$safeName.$rawExt.tmp")
                val artFile = File(artworkDir, "$safeName.jpg")

            try {
                _downloadStates.update { it + (track.id to DownloadStatus.Downloading(0.05f)) }

                val audioRequest = Request.Builder().url(track.streamUrl).build()
                okHttpClient.newCall(audioRequest).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code}")
                    }
                    val body = response.body ?: throw IllegalStateException("Empty audio response")
                    val totalBytes = body.contentLength().coerceAtLeast(1L)

                    body.byteStream().use { input ->
                        FileOutputStream(tempAudioFile).use { output ->
                            val buffer = ByteArray(8 * 1024)
                            var bytesRead: Int
                            var downloadedBytes = 0L
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                output.write(buffer, 0, bytesRead)
                                downloadedBytes += bytesRead
                                val progress = (downloadedBytes.toFloat() / totalBytes.toFloat())
                                    .coerceIn(0.05f, 0.95f)
                                _downloadStates.update {
                                    it + (track.id to DownloadStatus.Downloading(progress))
                                }
                            }
                        }
                    }
                }

                if (finalAudioFile.exists()) finalAudioFile.delete()
                if (!tempAudioFile.renameTo(finalAudioFile)) {
                    tempAudioFile.copyTo(finalAudioFile, overwrite = true)
                    tempAudioFile.delete()
                }

                var savedArtPath: String? = null
                if (track.artworkUrl.isNotBlank()) {
                    runCatching {
                        val artRequest = Request.Builder().url(track.artworkUrl).build()
                        okHttpClient.newCall(artRequest).execute().use { artResponse ->
                            if (artResponse.isSuccessful) {
                                artResponse.body?.byteStream()?.use { input ->
                                    FileOutputStream(artFile).use { output ->
                                        input.copyTo(output)
                                    }
                                    savedArtPath = artFile.absolutePath
                                }
                            }
                        }
                    }
                }

                val existing = trackDao.getTrackById(track.id)
                val updatedTrack = track.copy(
                    localAudioPath = finalAudioFile.absolutePath,
                    localArtworkPath = savedArtPath ?: existing?.localArtworkPath,
                    fileSizeBytes = finalAudioFile.length(),
                    isDownloaded = true,
                    isFavorite = existing?.isFavorite ?: track.isFavorite,
                    downloadedAt = System.currentTimeMillis()
                )
                trackDao.upsertTrack(updatedTrack.toEntity())
                _downloadStates.update { it + (track.id to DownloadStatus.Completed) }
            } catch (e: Exception) {
                tempAudioFile.delete()
                _downloadStates.update {
                    it + (track.id to DownloadStatus.Failed(e.message ?: "Download failed"))
                }
            }
            }
        }
    }

    suspend fun importLocalAudio(uri: Uri): Result<Track> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val displayName = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                } ?: "Imported Track"

            val ext = displayName.substringAfterLast('.', "mp3").lowercase().take(5)
            val id = "local_${UUID.randomUUID().toString().take(12)}"
            val targetAudio = File(audioDir, "$id.$ext")

            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetAudio).use { output ->
                    input.copyTo(output)
                }
            } ?: throw IllegalStateException("Unable to read selected audio file")

            val retriever = MediaMetadataRetriever()
            var title = displayName.substringBeforeLast('.')
            var artist = "Local Device Audio"
            var album = "Offline Import"
            var durationMs = 0L
            var artPath: String? = null

            try {
                retriever.setDataSource(targetAudio.absolutePath)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?.takeIf { it.isNotBlank() }?.let { title = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.takeIf { it.isNotBlank() }?.let { artist = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                    ?.takeIf { it.isNotBlank() }?.let { album = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.let { durationMs = it }

                retriever.embeddedPicture?.let { pictureBytes ->
                    val artFile = File(artworkDir, "$id.jpg")
                    FileOutputStream(artFile).use { it.write(pictureBytes) }
                    artPath = artFile.absolutePath
                }
            } catch (_: Exception) {
                // Keep filename fallback metadata if retriever fails
            } finally {
                runCatching { retriever.release() }
            }

            val track = Track(
                id = id,
                title = title,
                artist = artist,
                album = album,
                genre = "Local",
                language = "Local",
                artworkUrl = "",
                streamUrl = "",
                durationMs = durationMs,
                localAudioPath = targetAudio.absolutePath,
                localArtworkPath = artPath,
                fileSizeBytes = targetAudio.length(),
                isDownloaded = true,
                isFavorite = false,
                isLocalImport = true,
                downloadedAt = System.currentTimeMillis()
            )
            trackDao.upsertTrack(track.toEntity())
            track
        }
    }

    suspend fun deleteDownload(trackId: String) = withContext(Dispatchers.IO) {
        val existing = trackDao.getTrackById(trackId) ?: return@withContext
        existing.localAudioPath?.let { path -> runCatching { File(path).delete() } }
        existing.localArtworkPath?.let { path -> runCatching { File(path).delete() } }
        if (existing.isFavorite && !existing.isLocalImport && existing.streamUrl.isNotBlank()) {
            trackDao.upsertTrack(
                existing.copy(
                    localAudioPath = null,
                    localArtworkPath = null,
                    fileSizeBytes = 0L,
                    isDownloaded = false
                )
            )
        } else {
            trackDao.deleteTrackById(trackId)
        }
        _downloadStates.update { it - trackId }
    }
}
