package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AppTab
import com.example.ui.components.FloatingCapsuleNavBar
import com.example.ui.components.FloatingMiniPlayer
import com.example.ui.components.FullTurntablePlayerSheet
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.MintOffline
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SvaraTheme
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.viewmodel.MainViewModel
import kotlinx.serialization.Serializable

@Serializable
data object DiscoverRoute

@Serializable
data object SearchRoute

@Serializable
data object VaultRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SvaraTheme {
                SvaraAppRoot()
            }
        }
    }
}

@Composable
fun SvaraAppRoot(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val currentTab = when {
        currentRoute?.contains("SearchRoute") == true -> AppTab.SEARCH
        currentRoute?.contains("VaultRoute") == true -> AppTab.VAULT
        else -> AppTab.DISCOVER
    }

    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val activeRepoSlug by viewModel.activeRepoSlug.collectAsStateWithLifecycle()
    val repoTracksState by viewModel.repoTracksState.collectAsStateWithLifecycle()
    val discoverState by viewModel.discoverTracksState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResultsState by viewModel.searchResultsState.collectAsStateWithLifecycle()
    val downloadedTracks by viewModel.downloadedTracks.collectAsStateWithLifecycle()
    val favoriteTracks by viewModel.favoriteTracks.collectAsStateWithLifecycle()
    val vaultFilter by viewModel.vaultFilter.collectAsStateWithLifecycle()
    val selectedVaultLang by viewModel.selectedVaultLanguage.collectAsStateWithLifecycle()
    val downloadStates by viewModel.downloadStates.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val isPlayerExpanded by viewModel.isPlayerExpanded.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Playback works regardless; notification shows if granted */ }
    )

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.importLocalAudio(uri)
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    val navigateToTab: (AppTab) -> Unit = { tab ->
        val route: Any = when (tab) {
            AppTab.DISCOVER -> DiscoverRoute
            AppTab.SEARCH -> SearchRoute
            AppTab.VAULT -> VaultRoute
        }
        navController.navigate(route) {
            popUpTo(DiscoverRoute) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useNavigationRail = maxWidth >= 600.dp
        val hasMiniPlayer = playbackState.currentTrack != null
        val bottomPadding = when {
            useNavigationRail && hasMiniPlayer -> 96.dp
            useNavigationRail -> 24.dp
            hasMiniPlayer -> 174.dp
            else -> 98.dp
        }

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = VelvetCharcoal,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    AppTab.entries.forEach { tab ->
                        val selected = tab == currentTab
                        val icon = when (tab) {
                            AppTab.DISCOVER -> if (selected) Icons.Rounded.Album else Icons.Outlined.Album
                            AppTab.SEARCH -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
                            AppTab.VAULT -> if (selected) Icons.Rounded.LibraryMusic else Icons.Outlined.LibraryMusic
                        }
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTab(tab) },
                            icon = {
                                if (tab == AppTab.VAULT && downloadedTracks.isNotEmpty()) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MintOffline,
                                                contentColor = ObsidianBlack
                                            ) {
                                                Text(downloadedTracks.size.toString())
                                            }
                                        }
                                    ) {
                                        Icon(icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ObsidianBlack,
                                selectedTextColor = SaffronAmber,
                                indicatorColor = SaffronAmber,
                                unselectedIconColor = MutedLavender,
                                unselectedTextColor = MutedLavender
                            )
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .statusBarsPadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                NavHost(
                    navController = navController,
                    startDestination = DiscoverRoute,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                ) {
                    composable<DiscoverRoute> {
                        DiscoverScreen(
                            selectedLanguage = selectedLanguage,
                            activeRepoSlug = activeRepoSlug,
                            repoTracksState = repoTracksState,
                            discoverState = discoverState,
                            currentTrackId = playbackState.currentTrack?.id,
                            isPlaying = playbackState.isPlaying,
                            offlineCount = downloadedTracks.size,
                            downloadStates = downloadStates,
                            bottomContentPadding = bottomPadding,
                            onSelectLanguage = viewModel::selectLanguage,
                            onRefresh = viewModel::refreshDiscover,
                            onChangeRepo = viewModel::loadGitHubRepo,
                            onPlayTrack = viewModel::playTrack,
                            onShuffleMix = viewModel::shuffleAndPlay,
                            onDownloadTrack = viewModel::downloadTrack,
                            onDownloadAll = viewModel::downloadAllTracks,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenVault = { navigateToTab(AppTab.VAULT) }
                        )
                    }

                    composable<SearchRoute> {
                        SearchScreen(
                            searchQuery = searchQuery,
                            searchResultsState = searchResultsState,
                            currentTrackId = playbackState.currentTrack?.id,
                            isPlaying = playbackState.isPlaying,
                            downloadStates = downloadStates,
                            bottomContentPadding = bottomPadding,
                            onQueryChange = viewModel::onSearchQueryChange,
                            onTagClick = viewModel::searchByTag,
                            onPlayTrack = viewModel::playTrack,
                            onDownloadTrack = viewModel::downloadTrack,
                            onToggleFavorite = viewModel::toggleFavorite
                        )
                    }

                    composable<VaultRoute> {
                        VaultScreen(
                            downloadedTracks = downloadedTracks,
                            favoriteTracks = favoriteTracks,
                            vaultFilter = vaultFilter,
                            selectedLanguageFilter = selectedVaultLang,
                            currentTrackId = playbackState.currentTrack?.id,
                            isPlaying = playbackState.isPlaying,
                            downloadStates = downloadStates,
                            bottomContentPadding = bottomPadding,
                            onSelectVaultFilter = viewModel::setVaultFilter,
                            onSelectLanguageFilter = viewModel::setVaultLanguageFilter,
                            onPlayTrack = viewModel::playTrack,
                            onShuffleOffline = viewModel::shuffleAndPlay,
                            onDeleteDownload = viewModel::deleteDownload,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onImportAudioClick = {
                                audioPickerLauncher.launch(arrayOf("audio/*"))
                            },
                            onExploreClick = { navigateToTab(AppTab.DISCOVER) }
                        )
                    }
                }

                // Bottom Overlay: MiniPlayer + Capsule Navigation + Snackbar
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    if (hasMiniPlayer) {
                        FloatingMiniPlayer(
                            playbackState = playbackState,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onNextClick = viewModel::seekNext,
                            onExpandClick = { viewModel.setPlayerExpanded(true) }
                        )
                        if (!useNavigationRail) {
                            Spacer(modifier = Modifier.height(8.dp))
                        } else {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    if (!useNavigationRail) {
                        FloatingCapsuleNavBar(
                            currentTab = currentTab,
                            offlineCount = downloadedTracks.size,
                            onSelectTab = navigateToTab
                        )
                    }
                }
            }
        }

        // Immersive Vinyl Turntable Player Sheet
        FullTurntablePlayerSheet(
            visible = isPlayerExpanded,
            playbackState = playbackState,
            downloadStates = downloadStates,
            onDismiss = { viewModel.setPlayerExpanded(false) },
            onTogglePlayPause = viewModel::togglePlayPause,
            onSeekTo = viewModel::seekTo,
            onNext = viewModel::seekNext,
            onPrevious = viewModel::seekPrevious,
            onToggleShuffle = viewModel::toggleShuffle,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onToggleFavorite = viewModel::toggleFavorite,
            onDownloadTrack = viewModel::downloadTrack,
            onPlayQueueItem = { track ->
                viewModel.playTrack(track, playbackState.queue)
            }
        )
    }
}
