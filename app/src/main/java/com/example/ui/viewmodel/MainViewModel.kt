package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SvaraApplication
import com.example.data.MusicRepository
import com.example.data.model.DownloadStatus
import com.example.data.model.LanguageCategory
import com.example.data.model.Track
import com.example.playback.PlaybackUiState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiResult<out T> {
    data object Loading : UiResult<Nothing>
    data class Success<T>(val data: T) : UiResult<T>
    data class Error(val message: String) : UiResult<Nothing>
}

enum class VaultFilter(val label: String) {
    ALL("All Offline"),
    FAVORITES("Favorites")
}

@OptIn(FlowPreview::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SvaraApplication
    private val repository = app.musicRepository
    private val downloadManager = app.downloadManager
    private val playbackController = app.playbackController

    private val _selectedLanguage = MutableStateFlow(LanguageCategory.ALL)
    val selectedLanguage: StateFlow<LanguageCategory> = _selectedLanguage.asStateFlow()

    private val _activeRepoSlug = MutableStateFlow(
        "${MusicRepository.DEFAULT_REPO_OWNER}/${MusicRepository.DEFAULT_REPO_NAME}"
    )
    val activeRepoSlug: StateFlow<String> = _activeRepoSlug.asStateFlow()

    private val _rawRepoState = MutableStateFlow<UiResult<List<Track>>>(UiResult.Loading)
    private val _rawDiscoverState = MutableStateFlow<UiResult<List<Track>>>(UiResult.Loading)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _rawSearchState = MutableStateFlow<UiResult<List<Track>>>(UiResult.Success(emptyList()))

    private val _vaultFilter = MutableStateFlow(VaultFilter.ALL)
    val vaultFilter: StateFlow<VaultFilter> = _vaultFilter.asStateFlow()

    private val _selectedVaultLanguage = MutableStateFlow<String?>(null)
    val selectedVaultLanguage: StateFlow<String?> = _selectedVaultLanguage.asStateFlow()

    private val _isPlayerExpanded = MutableStateFlow(false)
    val isPlayerExpanded: StateFlow<Boolean> = _isPlayerExpanded.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val downloadStates: StateFlow<Map<String, DownloadStatus>> = downloadManager.downloadStates

    val playbackState: StateFlow<PlaybackUiState> = playbackController.playbackState

    val downloadedTracks: StateFlow<List<Track>> = repository.downloadedTracksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteTracks: StateFlow<List<Track>> = repository.favoriteTracksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val repoTracksState: StateFlow<UiResult<List<Track>>> = combine(
        _rawRepoState,
        repository.savedTracksMapFlow
    ) { result, savedMap ->
        when (result) {
            is UiResult.Loading -> UiResult.Loading
            is UiResult.Error -> result
            is UiResult.Success -> UiResult.Success(mergeTracksWithSaved(result.data, savedMap))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiResult.Loading)

    val discoverTracksState: StateFlow<UiResult<List<Track>>> = combine(
        _rawDiscoverState,
        repository.savedTracksMapFlow
    ) { result, savedMap ->
        when (result) {
            is UiResult.Loading -> UiResult.Loading
            is UiResult.Error -> result
            is UiResult.Success -> UiResult.Success(mergeTracksWithSaved(result.data, savedMap))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiResult.Loading)

    val searchResultsState: StateFlow<UiResult<List<Track>>> = combine(
        _rawSearchState,
        repository.savedTracksMapFlow
    ) { result, savedMap ->
        when (result) {
            is UiResult.Loading -> UiResult.Loading
            is UiResult.Error -> result
            is UiResult.Success -> UiResult.Success(mergeTracksWithSaved(result.data, savedMap))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiResult.Success(emptyList()))

    init {
        loadRepoFeed(
            owner = MusicRepository.DEFAULT_REPO_OWNER,
            repo = MusicRepository.DEFAULT_REPO_NAME,
            forceRefresh = false
        )
        loadLanguageFeed(LanguageCategory.ALL, forceRefresh = false)

        viewModelScope.launch {
            _searchQuery
                .debounce(420L)
                .distinctUntilChanged()
                .collect { query ->
                    performSearch(query)
                }
        }

        viewModelScope.launch {
            repository.savedTracksMapFlow.collect { savedMap ->
                val current = playbackController.playbackState.value.currentTrack
                if (current != null && savedMap.containsKey(current.id)) {
                    playbackController.updateTrackInQueue(savedMap[current.id]!!)
                }
            }
        }
    }

    fun selectLanguage(category: LanguageCategory) {
        if (_selectedLanguage.value == category && _rawDiscoverState.value is UiResult.Success) return
        _selectedLanguage.value = category
        loadLanguageFeed(category, forceRefresh = false)
    }

    fun refreshDiscover() {
        val (owner, repo) = parseRepoSlug(_activeRepoSlug.value)
        loadRepoFeed(owner, repo, forceRefresh = true)
        loadLanguageFeed(_selectedLanguage.value, forceRefresh = true)
    }

    fun loadGitHubRepo(input: String) {
        val (owner, repo) = parseRepoSlug(input)
        if (owner.isBlank() || repo.isBlank()) {
            _snackbarMessage.value = "Enter a valid GitHub repo like owner/repo"
            return
        }
        _activeRepoSlug.value = "$owner/$repo"
        loadRepoFeed(owner, repo, forceRefresh = true)
        _selectedLanguage.value = LanguageCategory.MY_REPO
    }

    private fun loadRepoFeed(owner: String, repo: String, forceRefresh: Boolean) {
        viewModelScope.launch {
            _rawRepoState.value = UiResult.Loading
            val result = repository.fetchGitHubRepoTracks(owner, repo, forceRefresh)
            _rawRepoState.value = result.fold(
                onSuccess = { tracks ->
                    if (_selectedLanguage.value == LanguageCategory.MY_REPO) {
                        _rawDiscoverState.value = UiResult.Success(tracks)
                    }
                    UiResult.Success(tracks)
                },
                onFailure = { err ->
                    val message = err.message ?: "Could not load $owner/$repo"
                    if (_selectedLanguage.value == LanguageCategory.MY_REPO) {
                        _rawDiscoverState.value = UiResult.Error(message)
                    }
                    UiResult.Error(message)
                }
            )
        }
    }

    private fun loadLanguageFeed(category: LanguageCategory, forceRefresh: Boolean) {
        if (category == LanguageCategory.MY_REPO) {
            val (owner, repo) = parseRepoSlug(_activeRepoSlug.value)
            loadRepoFeed(owner, repo, forceRefresh)
            return
        }
        viewModelScope.launch {
            _rawDiscoverState.value = UiResult.Loading
            val result = repository.fetchTracksByLanguage(category, forceRefresh)
            _rawDiscoverState.value = result.fold(
                onSuccess = { UiResult.Success(it) },
                onFailure = { UiResult.Error(it.message ?: "Could not load tracks") }
            )
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        if (newQuery.isBlank()) {
            _rawSearchState.value = UiResult.Success(emptyList())
        }
    }

    fun searchByTag(tag: String) {
        _searchQuery.value = tag
        viewModelScope.launch {
            performSearch(tag)
        }
    }

    private suspend fun performSearch(query: String) {
        if (query.isBlank()) {
            _rawSearchState.value = UiResult.Success(emptyList())
            return
        }
        _rawSearchState.value = UiResult.Loading
        val result = repository.searchCatalog(query)
        _rawSearchState.value = result.fold(
            onSuccess = { UiResult.Success(it) },
            onFailure = { UiResult.Error(it.message ?: "Search failed") }
        )
    }

    fun playTrack(track: Track, queueContext: List<Track>) {
        val list = if (queueContext.isNotEmpty()) queueContext else listOf(track)
        val index = list.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playbackController.playQueue(list, index)
    }

    fun shuffleAndPlay(tracks: List<Track>) {
        if (tracks.isEmpty()) return
        val shuffled = tracks.shuffled()
        playbackController.playQueue(shuffled, 0)
    }

    fun togglePlayPause() = playbackController.togglePlayPause()

    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)

    fun seekNext() = playbackController.seekNext()

    fun seekPrevious() = playbackController.seekPrevious()

    fun toggleShuffle() = playbackController.toggleShuffle()

    fun cycleRepeatMode() = playbackController.cycleRepeatMode()

    fun downloadTrack(track: Track) {
        if (track.isDownloaded && track.hasValidLocalAudio) {
            _snackbarMessage.value = "${track.title} is already in Offline Vault"
            return
        }
        downloadManager.downloadTrack(track)
        _snackbarMessage.value = "Saving ${track.title} for offline listening..."
    }

    fun downloadAllTracks(tracks: List<Track>) {
        val pending = tracks.filter { !it.isDownloaded || !it.hasValidLocalAudio }
        if (pending.isEmpty()) {
            _snackbarMessage.value = "All ${tracks.size} songs are already saved offline"
            return
        }
        pending.forEach { downloadManager.downloadTrack(it) }
        _snackbarMessage.value = "Downloading ${pending.size} songs to Offline Vault..."
    }

    fun deleteDownload(track: Track) {
        viewModelScope.launch {
            downloadManager.deleteDownload(track.id)
            _snackbarMessage.value = "Removed ${track.title} from Offline Vault"
        }
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch {
            repository.toggleFavorite(track)
        }
    }

    fun importLocalAudio(uri: Uri) {
        viewModelScope.launch {
            val result = downloadManager.importLocalAudio(uri)
            result.fold(
                onSuccess = { imported ->
                    _snackbarMessage.value = "Added ${imported.title} to Offline Vault"
                },
                onFailure = { err ->
                    _snackbarMessage.value = err.message ?: "Could not import audio file"
                }
            )
        }
    }

    fun setVaultFilter(filter: VaultFilter) {
        _vaultFilter.value = filter
    }

    fun setVaultLanguageFilter(language: String?) {
        _selectedVaultLanguage.value = language
    }

    fun setPlayerExpanded(expanded: Boolean) {
        _isPlayerExpanded.value = expanded
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    private fun parseRepoSlug(input: String): Pair<String, String> {
        val cleaned = input.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removeSuffix("/")
            .removeSuffix(".git")
        val parts = cleaned.split("/").filter { it.isNotBlank() }
        return if (parts.size >= 2) {
            parts[0] to parts[1]
        } else {
            "" to ""
        }
    }

    private fun mergeTracksWithSaved(
        remoteTracks: List<Track>,
        savedMap: Map<String, Track>
    ): List<Track> {
        return remoteTracks.map { track ->
            val saved = savedMap[track.id]
            if (saved != null) {
                track.copy(
                    localAudioPath = saved.localAudioPath,
                    localArtworkPath = saved.localArtworkPath,
                    fileSizeBytes = saved.fileSizeBytes,
                    isDownloaded = saved.isDownloaded && saved.hasValidLocalAudio,
                    isFavorite = saved.isFavorite,
                    downloadedAt = saved.downloadedAt
                )
            } else {
                track
            }
        }
    }
}
