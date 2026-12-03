package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DownloadStatus
import com.example.data.model.Track
import com.example.ui.components.TrackRowCard
import com.example.ui.components.formatFileSize
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MintOffline
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SlateStage
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.viewmodel.VaultFilter

@Composable
fun VaultScreen(
    downloadedTracks: List<Track>,
    favoriteTracks: List<Track>,
    vaultFilter: VaultFilter,
    selectedLanguageFilter: String?,
    currentTrackId: String?,
    isPlaying: Boolean,
    downloadStates: Map<String, DownloadStatus>,
    bottomContentPadding: Dp,
    onSelectVaultFilter: (VaultFilter) -> Unit,
    onSelectLanguageFilter: (String?) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onShuffleOffline: (List<Track>) -> Unit,
    onDeleteDownload: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onImportAudioClick: () -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalBytes = downloadedTracks.sumOf { it.fileSizeBytes }
    val baseList = when (vaultFilter) {
        VaultFilter.ALL -> downloadedTracks
        VaultFilter.FAVORITES -> favoriteTracks
    }
    val availableLanguages = downloadedTracks.map { it.language }.distinct().sorted()
    val displayedTracks = if (selectedLanguageFilter == null) {
        baseList
    } else {
        baseList.filter { it.language.equals(selectedLanguageFilter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Offline Vault Telemetry Header Card
        item(key = "vault_telemetry") {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = VelvetCharcoal,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MintOffline.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0E2920), VelvetCharcoal)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = MintOffline,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "100% OFFLINE LISTENING VAULT",
                                style = MaterialTheme.typography.labelMedium,
                                color = MintOffline
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "${downloadedTracks.size} Tracks Saved",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = IvoryText
                                )
                                val sizeLabel = formatFileSize(totalBytes).ifEmpty { "0 KB" }
                                Text(
                                    text = "$sizeLabel stored locally • Plays without internet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedLavender
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onShuffleOffline(downloadedTracks) },
                                enabled = downloadedTracks.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MintOffline,
                                    contentColor = ObsidianBlack
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vault_shuffle_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(id = R.string.shuffle_offline),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            OutlinedButton(
                                onClick = onImportAudioClick,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vault_import_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AudioFile,
                                    contentDescription = null,
                                    tint = IvoryText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(id = R.string.import_audio),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryText
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Vault Filter Pills
        item(key = "vault_filters") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(VaultFilter.entries, key = { it.name }) { filter ->
                    val selected = filter == vaultFilter && selectedLanguageFilter == null
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MintOffline else SlateStage,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                1.dp,
                                if (selected) MintOffline else SubtleOutline,
                                RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectVaultFilter(filter)
                                onSelectLanguageFilter(null)
                            }
                            .testTag("vault_filter_${filter.name}")
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) ObsidianBlack else IvoryText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }

                items(availableLanguages, key = { "lang_$it" }) { lang ->
                    val selected = selectedLanguageFilter == lang
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) SaffronAmber else ElevatedPlum,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, SubtleOutline, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectLanguageFilter(if (selected) null else lang)
                            }
                            .testTag("vault_lang_$lang")
                    ) {
                        Text(
                            text = lang,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) ObsidianBlack else IvoryText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // 3. Empty State or Offline Songs List
        if (displayedTracks.isEmpty()) {
            item(key = "vault_empty") {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = VelvetCharcoal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, SubtleOutline, RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_vault),
                            contentDescription = "Empty offline vault",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(id = R.string.vault_empty_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = IvoryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(id = R.string.vault_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavender,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onExploreClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SaffronAmber,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("vault_explore_cta")
                        ) {
                            Icon(Icons.Rounded.Explore, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Discover Songs to Download",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        } else {
            items(displayedTracks, key = { it.id }) { track ->
                TrackRowCard(
                    track = track,
                    isCurrentTrack = track.id == currentTrackId,
                    isPlaying = isPlaying && track.id == currentTrackId,
                    downloadStatus = downloadStates[track.id] ?: DownloadStatus.Idle,
                    onPlayClick = { onPlayTrack(track, displayedTracks) },
                    onDownloadClick = {},
                    onToggleFavorite = { onToggleFavorite(track) },
                    onDeleteDownload = if (track.isDownloaded) {
                        { onDeleteDownload(track) }
                    } else null,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
