package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DownloadStatus
import com.example.data.model.Track
import com.example.ui.components.TrackRowCard
import com.example.ui.theme.CrimsonCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MintOffline
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateStage
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmGold
import com.example.ui.viewmodel.UiResult

private data class CrateTile(
    val title: String,
    val subtitle: String,
    val query: String,
    val startColor: Color,
    val endColor: Color
)

private val quickArtists = listOf(
    "Anirudh",
    "A.R. Rahman",
    "Arijit Singh",
    "Sid Sriram",
    "Sushin Shyam",
    "Diljit Dosanjh",
    "BTS",
    "The Weeknd",
    "Ilaiyaraaja"
)

private val languageCrates = listOf(
    CrateTile("தமிழ் Beats", "Kollywood & Indie", "Anirudh Ravichander tamil", SaffronAmber, Color(0xFF541C0F)),
    CrateTile("हिन्दी Soul", "Bollywood Melodies", "Arijit Singh hindi", CrimsonCoral, Color(0xFF471226)),
    CrateTile("English Pop", "Global Chart", "The Weeknd", SkyCyan, Color(0xFF0E2B42)),
    CrateTile("తెలుగు Mass", "Tollywood Hits", "Sid Sriram telugu", WarmGold, Color(0xFF4A310B)),
    CrateTile("മലയാളം Vibe", "Mollywood Indie", "Sushin Shyam malayalam", MintOffline, Color(0xFF0B3829)),
    CrateTile("한국어 Wave", "K-Pop Essentials", "BTS", ElectricViolet, Color(0xFF28174D)),
    CrateTile("ਪੰਜਾਬੀ Bass", "Punjabi Anthems", "Diljit Dosanjh", Color(0xFFFF8A5B), Color(0xFF4B2113)),
    CrateTile("Español Fuego", "Latin & Urban", "Bad Bunny", Color(0xFFF43F5E), Color(0xFF42101B))
)

@Composable
fun SearchScreen(
    searchQuery: String,
    searchResultsState: UiResult<List<Track>>,
    currentTrackId: String?,
    isPlaying: Boolean,
    downloadStates: Map<String, DownloadStatus>,
    bottomContentPadding: Dp,
    onQueryChange: (String) -> Unit,
    onTagClick: (String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "search_header") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Crate Dig",
                    style = MaterialTheme.typography.displaySmall,
                    color = IvoryText
                )
                Text(
                    text = "Search any language, composer, or global vibe",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.search_hint),
                            color = MutedLavender
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = SaffronAmber
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("search_clear_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "Clear search",
                                    tint = MutedLavender
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            if (searchQuery.isNotBlank()) onTagClick(searchQuery)
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SlateStage,
                        unfocusedContainerColor = VelvetCharcoal,
                        focusedBorderColor = SaffronAmber,
                        unfocusedBorderColor = SubtleOutline,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }
        }

        // Quick Artist Pills
        item(key = "quick_tags") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickArtists, key = { it }) { tag ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedPlum,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, SubtleOutline, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                focusManager.clearFocus()
                                onTagClick(tag)
                            }
                            .testTag("quick_tag_$tag")
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        if (searchQuery.isBlank()) {
            item(key = "crates_heading") {
                Text(
                    text = "Browse Language Crates",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IvoryText,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            val rows = languageCrates.chunked(2)
            items(rows.size) { rowIdx ->
                val pair = rows[rowIdx]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { crate ->
                        CrateCard(
                            crate = crate,
                            onClick = { onTagClick(crate.query) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            when (searchResultsState) {
                is UiResult.Loading -> {
                    item(key = "search_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = SaffronAmber)
                        }
                    }
                }

                is UiResult.Error -> {
                    item(key = "search_error") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = VelvetCharcoal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = searchResultsState.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MutedLavender,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                }

                is UiResult.Success -> {
                    val results = searchResultsState.data
                    if (results.isEmpty()) {
                        item(key = "search_empty") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No matching tracks for \"$searchQuery\". Try another artist or language.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MutedLavender
                                )
                            }
                        }
                    } else {
                        item(key = "results_count") {
                            Text(
                                text = "${results.size} RESULTS",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmGold,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        items(results, key = { it.id }) { track ->
                            TrackRowCard(
                                track = track,
                                isCurrentTrack = track.id == currentTrackId,
                                isPlaying = isPlaying && track.id == currentTrackId,
                                downloadStatus = downloadStates[track.id] ?: DownloadStatus.Idle,
                                onPlayClick = { onPlayTrack(track, results) },
                                onDownloadClick = { onDownloadTrack(track) },
                                onToggleFavorite = { onToggleFavorite(track) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CrateCard(
    crate: CrateTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .height(106.dp)
            .border(1.dp, SubtleOutline.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("crate_${crate.query}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(crate.endColor, ObsidianBlack)
                    )
                )
                .padding(14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = crate.startColor.copy(alpha = 0.35f),
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.BottomEnd)
            )
            Column(
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    text = crate.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = crate.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = crate.startColor
                )
            }
        }
    }
}
