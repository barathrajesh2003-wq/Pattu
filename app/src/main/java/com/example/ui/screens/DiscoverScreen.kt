package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DownloadStatus
import com.example.data.model.LanguageCategory
import com.example.data.model.Track
import com.example.ui.components.ArtworkImage
import com.example.ui.components.DownloadProgressButton
import com.example.ui.components.TrackRowCard
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MintOffline
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SlateStage
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmGold
import com.example.ui.viewmodel.UiResult

@Composable
fun DiscoverScreen(
    selectedLanguage: LanguageCategory,
    activeRepoSlug: String,
    repoTracksState: UiResult<List<Track>>,
    discoverState: UiResult<List<Track>>,
    currentTrackId: String?,
    isPlaying: Boolean,
    offlineCount: Int,
    downloadStates: Map<String, DownloadStatus>,
    bottomContentPadding: Dp,
    onSelectLanguage: (LanguageCategory) -> Unit,
    onRefresh: () -> Unit,
    onChangeRepo: (String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onShuffleMix: (List<Track>) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onDownloadAll: (List<Track>) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onOpenVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tracks = (discoverState as? UiResult.Success)?.data.orEmpty()
    val repoTracks = (repoTracksState as? UiResult.Success)?.data.orEmpty()
    val featuredTracks = tracks.take(6)
    var showRepoDialog by remember { mutableStateOf(false) }

    if (showRepoDialog) {
        var repoInput by remember(activeRepoSlug) { mutableStateOf(activeRepoSlug) }
        AlertDialog(
            onDismissRequest = { showRepoDialog = false },
            containerColor = VelvetCharcoal,
            title = {
                Text(
                    text = "GitHub Song Crate",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IvoryText
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter a public GitHub repo (owner/repo) containing .mp3, .m4a, .wav, or .flac songs:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLavender
                    )
                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = { repoInput = it },
                        singleLine = true,
                        label = { Text("owner/repo") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("repo_slug_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("barathrajesh2003-wq/SONG", "barathrajesh2003-wq/Music").forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ElevatedPlum,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { repoInput = preset }
                            ) {
                                Text(
                                    text = preset.substringAfter('/'),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onChangeRepo(repoInput)
                        showRepoDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronAmber,
                        contentColor = ObsidianBlack
                    ),
                    modifier = Modifier.testTag("repo_dialog_load_btn")
                ) {
                    Text("Load Songs")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRepoDialog = false }) {
                    Text("Cancel", color = MutedLavender)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Editorial Hero Stage Card
        item(key = "hero_stage") {
            HeroVinylStageCard(
                offlineCount = offlineCount,
                hasTracks = tracks.isNotEmpty(),
                onShuffleMix = { onShuffleMix(tracks) },
                onOpenVault = onOpenVault,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 2. GitHub Repo Crate Card (barathrajesh2003-wq/SONG)
        item(key = "github_repo_crate") {
            GitHubRepoBannerCard(
                repoSlug = activeRepoSlug,
                repoTracksState = repoTracksState,
                onPlayAll = {
                    if (repoTracks.isNotEmpty()) {
                        onPlayTrack(repoTracks.first(), repoTracks)
                    }
                },
                onDownloadAll = { onDownloadAll(repoTracks) },
                onRefresh = onRefresh,
                onOpenSwitchDialog = { showRepoDialog = true },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 3. Global Language Orbital Strip
        item(key = "language_strip") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "SOUND BY LANGUAGE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedLavender,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(LanguageCategory.entries, key = { it.id }) { category ->
                        val isSelected = category == selectedLanguage
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) SaffronAmber else SlateStage,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) WarmGold else SubtleOutline,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectLanguage(category) }
                                .testTag("lang_chip_${category.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = category.nativeLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) ObsidianBlack else IvoryText
                                )
                                if (category.nativeLabel != category.englishLabel) {
                                    Text(
                                        text = category.englishLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) ObsidianBlack.copy(alpha = 0.78f) else MutedLavender
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        when (discoverState) {
            is UiResult.Loading -> {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = SaffronAmber)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Tuning ${selectedLanguage.englishLabel} frequencies...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLavender
                            )
                        }
                    }
                }
            }

            is UiResult.Error -> {
                item(key = "error") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = VelvetCharcoal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(1.dp, SubtleOutline, RoundedCornerShape(24.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = "No network",
                                tint = WarmGold,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Could Not Load Tracks",
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = discoverState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLavender
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(
                                    onClick = onRefresh,
                                    modifier = Modifier.testTag("discover_retry_btn")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retry")
                                }
                                Button(
                                    onClick = onOpenVault,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MintOffline,
                                        contentColor = ObsidianBlack
                                    ),
                                    modifier = Modifier.testTag("error_open_vault_btn")
                                ) {
                                    Icon(Icons.Rounded.OfflinePin, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Offline Vault ($offlineCount)")
                                }
                            }
                        }
                    }
                }
            }

            is UiResult.Success -> {
                // 4. Featured Vinyl Sleeve Carousel
                if (featuredTracks.isNotEmpty()) {
                    item(key = "featured_carousel") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedLanguage.englishLabel} Turntable Picks",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = IvoryText
                                )
                                Text(
                                    text = "${tracks.size} TRACKS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmGold
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(featuredTracks, key = { "feat_${it.id}" }) { track ->
                                    FeaturedVinylCard(
                                        track = track,
                                        isCurrent = track.id == currentTrackId,
                                        downloadStatus = downloadStates[track.id] ?: DownloadStatus.Idle,
                                        onPlayClick = { onPlayTrack(track, tracks) },
                                        onDownloadClick = { onDownloadTrack(track) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Full Track Feed Header
                item(key = "feed_header") {
                    Text(
                        text = if (selectedLanguage == LanguageCategory.MY_REPO) {
                            "All Songs in $activeRepoSlug"
                        } else {
                            "Fresh Pressings"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = IvoryText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                }

                items(tracks, key = { it.id }) { track ->
                    TrackRowCard(
                        track = track,
                        isCurrentTrack = track.id == currentTrackId,
                        isPlaying = isPlaying && track.id == currentTrackId,
                        downloadStatus = downloadStates[track.id] ?: DownloadStatus.Idle,
                        onPlayClick = { onPlayTrack(track, tracks) },
                        onDownloadClick = { onDownloadTrack(track) },
                        onToggleFavorite = { onToggleFavorite(track) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GitHubRepoBannerCard(
    repoSlug: String,
    repoTracksState: UiResult<List<Track>>,
    onPlayAll: () -> Unit,
    onDownloadAll: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSwitchDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = VelvetCharcoal,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF23173D), VelvetCharcoal)
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderSpecial,
                            contentDescription = null,
                            tint = ElectricViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "GITHUB CRATE",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricViolet
                            )
                            Text(
                                text = repoSlug,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("repo_refresh_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh repo",
                                tint = IvoryText
                            )
                        }
                        IconButton(
                            onClick = onOpenSwitchDialog,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("repo_switch_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Switch GitHub repo",
                                tint = WarmGold
                            )
                        }
                    }
                }

                when (repoTracksState) {
                    is UiResult.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = ElectricViolet,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Scanning repository for audio files...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLavender
                            )
                        }
                    }

                    is UiResult.Error -> {
                        Text(
                            text = repoTracksState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavender
                        )
                    }

                    is UiResult.Success -> {
                        val songs = repoTracksState.data
                        if (songs.isEmpty()) {
                            Text(
                                text = "Repo connected, but no .mp3 / .m4a / .wav / .flac files were found yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLavender
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudDone,
                                        contentDescription = null,
                                        tint = MintOffline,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${songs.size} songs ready",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MintOffline
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = onDownloadAll,
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("repo_download_all_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DownloadForOffline,
                                            contentDescription = null,
                                            tint = MintOffline,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Save All",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = IvoryText
                                        )
                                    }

                                    Button(
                                        onClick = onPlayAll,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ElectricViolet,
                                            contentColor = IvoryText
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("repo_play_all_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Play All",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroVinylStageCard(
    offlineCount: Int,
    hasTracks: Boolean,
    onShuffleMix: () -> Unit,
    onOpenVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = VelvetCharcoal,
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .border(1.dp, SubtleOutline, RoundedCornerShape(28.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_vinyl_stage),
                contentDescription = "Earphone turntable stage",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBlack.copy(alpha = 0.92f),
                                ObsidianBlack.copy(alpha = 0.65f),
                                ObsidianBlack.copy(alpha = 0.28f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.hero_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBlack.copy(alpha = 0.72f),
                        modifier = Modifier
                            .border(1.dp, MintOffline.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenVault)
                            .testTag("hero_vault_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = MintOffline,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$offlineCount OFFLINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintOffline
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(id = R.string.hero_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = IvoryText
                )

                Button(
                    onClick = onShuffleMix,
                    enabled = hasTracks,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronAmber,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("hero_shuffle_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Spin Global Mix",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedVinylCard(
    track: Track,
    isCurrent: Boolean,
    downloadStatus: DownloadStatus,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(184.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(VelvetCharcoal)
            .border(
                1.dp,
                if (isCurrent) SaffronAmber else SubtleOutline.copy(alpha = 0.7f),
                RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onPlayClick)
            .padding(12.dp)
            .testTag("featured_card_${track.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Canvas(
                modifier = Modifier
                    .size(124.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = (-2).dp)
            ) {
                drawCircle(color = Color(0xFF0A090E))
                drawCircle(
                    color = Color.White.copy(alpha = 0.09f),
                    radius = size.minDimension * 0.40f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.minDimension * 0.28f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
                )
                drawCircle(
                    color = if (track.isDownloaded) MintOffline else SaffronAmber,
                    radius = size.minDimension * 0.14f
                )
            }

            Box(modifier = Modifier.size(134.dp)) {
                ArtworkImage(
                    model = track.effectiveArtworkModel,
                    contentDescription = track.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, SubtleOutline, RoundedCornerShape(16.dp))
                )
                Surface(
                    shape = CircleShape,
                    color = ObsidianBlack.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play",
                            tint = SaffronAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = track.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isCurrent) WarmGold else IvoryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = track.artist,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedLavender,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ElevatedPlum
            ) {
                Text(
                    text = track.language.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmGold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }

            DownloadProgressButton(
                track = track,
                downloadStatus = downloadStatus,
                onDownloadClick = onDownloadClick
            )
        }
    }
}
