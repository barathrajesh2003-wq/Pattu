package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.data.model.DownloadStatus
import com.example.data.model.Track
import com.example.playback.PlaybackUiState
import com.example.ui.theme.CrimsonCoral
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

enum class AppTab(val label: String, val tag: String) {
    DISCOVER("Stage", "nav_stage"),
    SEARCH("Explore", "nav_explore"),
    VAULT("Vault", "nav_vault")
}

@Composable
fun FloatingCapsuleNavBar(
    currentTab: AppTab,
    offlineCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = VelvetCharcoal.copy(alpha = 0.96f),
            tonalElevation = 8.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleOutline, RoundedCornerShape(32.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val icon = when (tab) {
                        AppTab.DISCOVER -> if (selected) Icons.Rounded.Album else Icons.Outlined.Album
                        AppTab.SEARCH -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
                        AppTab.VAULT -> if (selected) Icons.Rounded.LibraryMusic else Icons.Outlined.LibraryMusic
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (selected) SaffronAmber else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag(tab.tag)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (tab == AppTab.VAULT && offlineCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = if (selected) ObsidianBlack else MintOffline,
                                            contentColor = if (selected) MintOffline else ObsidianBlack
                                        ) {
                                            Text(
                                                text = offlineCount.coerceAtMost(99).toString(),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.label,
                                        tint = if (selected) ObsidianBlack else MutedLavender,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) ObsidianBlack else MutedLavender,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) ObsidianBlack else MutedLavender,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingMiniPlayer(
    playbackState: PlaybackUiState,
    onTogglePlayPause: () -> Unit,
    onNextClick: () -> Unit,
    onExpandClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = playbackState.currentTrack ?: return
    val progress = if (playbackState.durationMs > 0L) {
        (playbackState.currentPositionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SlateStage.copy(alpha = 0.97f),
        shadowElevation = 14.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .border(
                width = 1.dp,
                color = if (playbackState.playingFromOfflineFile) MintOffline.copy(alpha = 0.45f)
                else SaffronAmber.copy(alpha = 0.45f),
                shape = RoundedCornerShape(22.dp)
            )
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onExpandClick)
            .testTag("mini_player_bar")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArtworkImage(
                    model = track.effectiveArtworkModel,
                    contentDescription = "Now playing artwork",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(
                            1.5.dp,
                            if (playbackState.playingFromOfflineFile) MintOffline else WarmGold,
                            CircleShape
                        )
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = IvoryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavender,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = if (playbackState.playingFromOfflineFile) "• OFFLINE" else "• ${track.language.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (playbackState.playingFromOfflineFile) MintOffline else WarmGold,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mini_play_pause_btn")
                ) {
                    if (playbackState.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = SaffronAmber,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or pause",
                            tint = IvoryText,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onNextClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mini_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next track",
                        tint = IvoryText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = if (playbackState.playingFromOfflineFile) MintOffline else SaffronAmber,
                trackColor = SubtleOutline.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
fun FullTurntablePlayerSheet(
    visible: Boolean,
    playbackState: PlaybackUiState,
    downloadStates: Map<String, DownloadStatus>,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onPlayQueueItem: (Track) -> Unit
) {
    AnimatedVisibility(
        visible = visible && playbackState.currentTrack != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        BackHandler(enabled = visible) { onDismiss() }
        val track = playbackState.currentTrack ?: return@AnimatedVisibility
        val isOffline = track.isDownloaded && track.hasValidLocalAudio
        val downloadStatus = downloadStates[track.id] ?: DownloadStatus.Idle
        var showQueue by remember { mutableStateOf(false) }

        val duration = playbackState.durationMs.coerceAtLeast(1L)
        val progress = (playbackState.currentPositionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (isOffline) Color(0xFF0D201A) else Color(0xFF261411),
                            ObsidianBlack,
                            ObsidianBlack
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("player_collapse_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Minimize player",
                            tint = IvoryText,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedPlum
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isOffline) {
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = MintOffline,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = if (isOffline) "OFFLINE VAULT • ${track.language.uppercase()}"
                                else "STREAMING • ${track.language.uppercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isOffline) MintOffline else WarmGold
                            )
                        }
                    }

                    IconButton(
                        onClick = { showQueue = !showQueue },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("player_queue_toggle_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Toggle queue",
                            tint = if (showQueue) SaffronAmber else IvoryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!showQueue) {
                    // Spinning Vinyl Turntable Disc
                    TurntableVinylDisc(
                        artworkModel = track.effectiveArtworkModel,
                        isPlaying = playbackState.isPlaying,
                        isOffline = isOffline,
                        discSize = 256.dp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Title & Artist + Quick Favorite/Download
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${track.artist} • ${track.album}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MutedLavender,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { onToggleFavorite(track) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("player_favorite_btn")
                        ) {
                            Icon(
                                imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle favorite",
                                tint = if (track.isFavorite) CrimsonCoral else IvoryText,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        DownloadProgressButton(
                            track = track,
                            downloadStatus = downloadStatus,
                            onDownloadClick = { onDownloadTrack(track) }
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Tactile Waveform Scrubber
                    WaveformSeekBar(
                        progress = progress,
                        seedKey = track.id,
                        isOffline = isOffline,
                        onSeekProgress = { fraction ->
                            onSeekTo((fraction * duration).toLong())
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDurationMs(playbackState.currentPositionMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedLavender
                        )
                        Text(
                            text = formatDurationMs(duration),
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedLavender
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Transport Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onToggleShuffle,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("player_shuffle_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (playbackState.shuffleEnabled) SaffronAmber else MutedLavender,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = onPrevious,
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("player_prev_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous track",
                                tint = IvoryText,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (isOffline) MintOffline else SaffronAmber,
                            shadowElevation = 12.dp,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onTogglePlayPause)
                                .testTag("player_play_pause_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (playbackState.isBuffering) {
                                    CircularProgressIndicator(
                                        color = ObsidianBlack,
                                        modifier = Modifier.size(28.dp),
                                        strokeWidth = 3.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play or pause",
                                        tint = ObsidianBlack,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onNext,
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("player_next_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next track",
                                tint = IvoryText,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        IconButton(
                            onClick = onCycleRepeat,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("player_repeat_btn")
                        ) {
                            val repeatIcon = if (playbackState.repeatMode == Player.REPEAT_MODE_ONE) {
                                Icons.Rounded.RepeatOne
                            } else {
                                Icons.Rounded.Repeat
                            }
                            Icon(
                                imageVector = repeatIcon,
                                contentDescription = "Repeat mode",
                                tint = if (playbackState.repeatMode != Player.REPEAT_MODE_OFF) SaffronAmber else MutedLavender,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    if (!isOffline) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SlateStage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onDownloadTrack(track) }
                                .testTag("player_save_offline_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DownloadForOffline,
                                    contentDescription = null,
                                    tint = MintOffline,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Save to Offline Vault to listen without internet",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    // Up Next Queue Drawer
                    Text(
                        text = "Up Next (${playbackState.queue.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = IvoryText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(460.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(playbackState.queue, key = { idx, item -> "${item.id}_$idx" }) { idx, qTrack ->
                            val isActive = idx == playbackState.currentIndex
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isActive) ElevatedPlum else VelvetCharcoal,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onPlayQueueItem(qTrack) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ArtworkImage(
                                        model = qTrack.effectiveArtworkModel,
                                        contentDescription = qTrack.title,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = qTrack.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isActive) WarmGold else IvoryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${qTrack.artist} • ${qTrack.language}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedLavender,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isActive && playbackState.isPlaying) {
                                        AnimatedEqualizerBars()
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
