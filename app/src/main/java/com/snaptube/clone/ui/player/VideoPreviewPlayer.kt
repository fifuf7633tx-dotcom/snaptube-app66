package com.snaptube.clone.ui.player

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.snaptube.clone.data.model.MediaType
import com.snaptube.clone.data.model.VideoDetails
import com.snaptube.clone.ui.theme.BrandGradient
import com.snaptube.clone.ui.theme.BrandPink
import com.snaptube.clone.ui.theme.BrandViolet

private const val PREVIEW_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:128.0) Gecko/20100101 Firefox/128.0"

/**
 * Plays the video right inside the detail screen. Shows the thumbnail with a
 * big play button first; tapping it streams the best available stream.
 */
@OptIn(UnstableApi::class)
@Composable
fun VideoPreviewPlayer(
    video: VideoDetails,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var started by remember(video.webpageUrl) { mutableStateOf(false) }
    var error by remember(video.webpageUrl) { mutableStateOf<String?>(null) }

    // Progressive stream (video+audio in one file) is the most reliable choice.
    val progressive = remember(video) {
        video.formats
            .filter { it.type == MediaType.VIDEO && !it.requiresMux && it.downloadUrl.isNotBlank() }
            .maxByOrNull { it.bitrateKbps }
    }
    // Otherwise merge a video-only and an audio-only track on the fly.
    val merged = remember(video) {
        video.formats
            .filter {
                it.type == MediaType.VIDEO && it.requiresMux &&
                    it.downloadUrl.isNotBlank() && !it.audioUrl.isNullOrBlank()
            }
            .minByOrNull { it.bitrateKbps }
    }

    Box(modifier = modifier.background(Color.Black)) {
        if (!started) {
            AsyncImage(
                model = video.thumbnailUrl,
                contentDescription = video.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.5f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.6f)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(68.dp)
                    .shadow(16.dp, CircleShape, ambientColor = BrandViolet, spotColor = BrandPink)
                    .clip(CircleShape)
                    .background(BrandGradient)
                    .clickable {
                        if (progressive == null && merged == null) {
                            error = "No playable stream found"
                        } else {
                            started = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = video.durationFormatted,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            val player = remember(video.webpageUrl) {
                val http = DefaultHttpDataSource.Factory()
                    .setUserAgent(PREVIEW_USER_AGENT)
                    .setAllowCrossProtocolRedirects(true)
                val factory = ProgressiveMediaSource.Factory(http)
                ExoPlayer.Builder(context).build().apply {
                    if (progressive != null) {
                        setMediaSource(
                            factory.createMediaSource(MediaItem.fromUri(progressive.downloadUrl))
                        )
                    } else if (merged != null) {
                        setMediaSource(
                            MergingMediaSource(
                                factory.createMediaSource(MediaItem.fromUri(merged.downloadUrl)),
                                factory.createMediaSource(MediaItem.fromUri(merged.audioUrl.orEmpty()))
                            )
                        )
                    }
                    prepare()
                    playWhenReady = true
                }
            }

            DisposableEffect(player) {
                val listener = object : Player.Listener {
                    override fun onPlayerError(e: PlaybackException) {
                        error = "Playback error: ${e.errorCodeName}"
                    }
                }
                player.addListener(listener)
                onDispose {
                    player.removeListener(listener)
                    player.release()
                }
            }

            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = true
                        controllerAutoShow = true
                    }
                },
                update = { it.player = player },
                modifier = Modifier.fillMaxSize()
            )
        }

        error?.let { message ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text = message, color = Color.White, fontSize = 12.sp)
            }
        }
    }
}
