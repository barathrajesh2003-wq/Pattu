package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.model.DownloadStatus
import com.example.data.model.Track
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
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.delay

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return ""
    val kb = bytes / 1024.0
    return if (kb < 1024.0) {
        "${kb.toInt()} KB"
    } else {
        "%.1f MB".format(kb / 1024.0)
    }
}

@Composable
fun ArtworkImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    if (model == null) {
        Image(
            painter = painterResource(id = R.drawable.img_default_album),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        SubcomposeAsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = {
                Image(
                    painter = painterResource(id = R.drawable.img_default_album),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            },
            error = {
                Image(
                    painter = painterResource(id = R.drawable.img_default_album),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    }
}

@Composable
fun TurntableVinylDisc(
    artworkModel: Any?,
    isPlaying: Boolean,
    isOffline: Boolean,
    modifier: Modifier = Modifier,
    discSize: Dp = 268.dp
) {
    var rotationAngle by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            rotationAngle = (rotationAngle + 1.2f) % 360f
            delay(16L)
        }
    }

    val tonearmAngle by animateFloatAsState(
        targetValue = if (isPlaying) 22f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 180f),
        label = "tonearm_angle"
    )

    Box(
        modifier = modifier.size(discSize + 32.dp),
        contentAlignment = Alignment.Center
    ) {
        // Ambient glow behind vinyl
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glowColor = if (isOffline) MintOffline else SaffronAmber
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = if (isPlaying) 0.28f else 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.52f
                )
            )
        }

        // Spinning Vinyl Platter
        Box(
            modifier = Modifier
                .size(discSize)
                .rotate(rotationAngle),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                // Vinyl base
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1E1C26), Color(0xFF09080D)),
                        center = center,
                        radius = radius
                    )
                )
                // Specular highlight wedge
                drawCircle(
                    brush = Brush.sweepGradient(
                        0.0f to Color.White.copy(alpha = 0.08f),
                        0.18f to Color.Transparent,
                        0.5f to Color.White.copy(alpha = 0.07f),
                        0.72f to Color.Transparent,
                        1.0f to Color.White.copy(alpha = 0.08f),
                        center = center
                    )
                )
                // Micro-grooves
                val grooveCount = 14
                for (i in 1..grooveCount) {
                    val fraction = 0.44f + (i.toFloat() / grooveCount) * 0.52f
                    drawCircle(
                        color = Color.White.copy(alpha = if (i % 3 == 0) 0.10f else 0.04f),
                        radius = radius * fraction,
                        style = Stroke(width = 1.2f)
                    )
                }
                // Outer rim ring
                drawCircle(
                    color = (if (isOffline) MintOffline else SaffronAmber).copy(alpha = 0.45f),
                    radius = radius - 2f,
                    style = Stroke(width = 2.5f)
                )
            }

            // Center album art label
            ArtworkImage(
                model = artworkModel,
                contentDescription = "Spinning album cover",
                modifier = Modifier
                    .size(discSize * 0.46f)
                    .clip(CircleShape)
                    .border(2.5.dp, WarmGold.copy(alpha = 0.7f), CircleShape)
            )

            // Center spindle hole
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack)
                    .border(2.dp, IvoryText.copy(alpha = 0.65f), CircleShape)
            )
        }

        // Pivoting Metallic Tonearm
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pivot = Offset(size.width * 0.88f, size.height * 0.14f)
            // Pivot base
            drawCircle(
                color = ElevatedPlum,
                radius = 18f,
                center = pivot
            )
            drawCircle(
                color = WarmGold.copy(alpha = 0.8f),
                radius = 7f,
                center = pivot
            )
            rotate(degrees = tonearmAngle, pivot = pivot) {
                val elbow = Offset(pivot.x - 28f, pivot.y + size.height * 0.34f)
                val stylusTip = Offset(elbow.x - 42f, elbow.y + 42f)

                drawLine(
                    color = Color(0xFFD5CFE6),
                    start = pivot,
                    end = elbow,
                    strokeWidth = 7f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFFB3ACC8),
                    start = elbow,
                    end = stylusTip,
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = SaffronAmber,
                    topLeft = Offset(stylusTip.x - 10f, stylusTip.y - 6f),
                    size = Size(20f, 14f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

@Composable
fun WaveformSeekBar(
    progress: Float,
    seedKey: String,
    isOffline: Boolean,
    onSeekProgress: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val barHeights = remember(seedKey) {
        val hash = seedKey.hashCode()
        List(44) { idx ->
            val wave = abs(sin((idx * 0.48 + (hash % 17) * 0.3).toDouble())).toFloat()
            (0.22f + wave * 0.78f).coerceIn(0.22f, 1f)
        }
    }
    val activeColor = if (isOffline) MintOffline else SaffronAmber

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .pointerInput(seedKey) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        onSeekProgress((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            .pointerInput(seedKey) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    if (size.width > 0) {
                        onSeekProgress((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val count = barHeights.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.56f).coerceAtLeast(3f)
            val maxBarHeight = size.height * 0.82f

            barHeights.forEachIndexed { index, amplitude ->
                val barFraction = index.toFloat() / count.toFloat()
                val isPlayed = barFraction <= clampedProgress
                val barH = maxBarHeight * amplitude
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                val top = (size.height - barH) / 2f

                drawRoundRect(
                    color = if (isPlayed) activeColor else SubtleOutline.copy(alpha = 0.85f),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            }
        }
    }
}

@Composable
fun AnimatedEqualizerBars(
    modifier: Modifier = Modifier,
    color: Color = SaffronAmber
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(290, easing = LinearEasing), RepeatMode.Reverse),
        label = "b3"
    )

    Row(
        modifier = modifier.size(18.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height((16.dp * fraction).coerceAtLeast(4.dp))
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun DownloadProgressButton(
    track: Track,
    downloadStatus: DownloadStatus,
    onDownloadClick: () -> Unit,
    onDeleteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    when {
        track.isDownloaded && track.hasValidLocalAudio -> {
            if (onDeleteClick != null) {
                IconButton(
                    onClick = onDeleteClick,
                    modifier = modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_download_btn_${track.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove offline download",
                        tint = MutedLavender
                    )
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = MintOffline.copy(alpha = 0.16f),
                    modifier = modifier
                        .minimumInteractiveComponentSize()
                        .testTag("downloaded_badge_${track.id}")
                ) {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = "Saved offline",
                            tint = MintOffline,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
        downloadStatus is DownloadStatus.Downloading -> {
            Box(
                modifier = modifier
                    .size(48.dp)
                    .testTag("downloading_indicator_${track.id}"),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { downloadStatus.progress },
                    modifier = Modifier.size(26.dp),
                    color = MintOffline,
                    trackColor = SubtleOutline,
                    strokeWidth = 2.8.dp
                )
            }
        }
        else -> {
            IconButton(
                onClick = onDownloadClick,
                modifier = modifier
                    .minimumInteractiveComponentSize()
                    .testTag("download_btn_${track.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DownloadForOffline,
                    contentDescription = "Download ${track.title} for offline playback",
                    tint = IvoryText.copy(alpha = 0.85f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun TrackRowCard(
    track: Track,
    isCurrentTrack: Boolean,
    isPlaying: Boolean,
    downloadStatus: DownloadStatus,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDeleteDownload: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isCurrentTrack -> SaffronAmber.copy(alpha = 0.7f)
            track.isDownloaded -> MintOffline.copy(alpha = 0.28f)
            else -> SubtleOutline.copy(alpha = 0.5f)
        },
        label = "card_border"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isCurrentTrack) SlateStage else VelvetCharcoal,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onPlayClick)
            .testTag("track_row_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                ArtworkImage(
                    model = track.effectiveArtworkModel,
                    contentDescription = "${track.title} album art",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                )
                if (isCurrentTrack) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianBlack.copy(alpha = 0.58f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPlaying) {
                            AnimatedEqualizerBars(color = SaffronAmber)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = "Paused track",
                                tint = SaffronAmber
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isCurrentTrack) WarmGold else IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ElevatedPlum
                    ) {
                        Text(
                            text = track.language.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (track.isDownloaded && track.hasValidLocalAudio) {
                        val sizeText = formatFileSize(track.fileSizeBytes)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MintOffline.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MintOffline,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = if (sizeText.isNotEmpty()) "OFFLINE • $sizeText" else "OFFLINE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MintOffline
                                )
                            }
                        }
                    } else if (track.durationMs > 0L) {
                        Text(
                            text = formatDurationMs(track.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedLavender
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("fav_btn_${track.id}")
            ) {
                Icon(
                    imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (track.isFavorite) "Remove favorite" else "Favorite track",
                    tint = if (track.isFavorite) CrimsonCoral else MutedLavender,
                    modifier = Modifier.size(20.dp)
                )
            }

            DownloadProgressButton(
                track = track,
                downloadStatus = downloadStatus,
                onDownloadClick = onDownloadClick,
                onDeleteClick = onDeleteDownload
            )
        }
    }
}
