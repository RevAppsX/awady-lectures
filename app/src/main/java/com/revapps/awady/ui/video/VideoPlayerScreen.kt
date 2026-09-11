package com.revapps.awady.ui.video

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

/**
 * Plays either:
 *  - a GitHub-hosted video file (videoUrl) via ExoPlayer, preferred when
 *    available: no ads, works offline once ExoPlayer has buffered it, same
 *    player stack already used for audio; or
 *  - a YouTube video (youtubeVideoId) via YouTube's own official iframe
 *    embed in a WebView. This is the sanctioned way to show YouTube content
 *    inside another app -- it keeps YouTube's own player, branding and ads
 *    intact, unlike extracting/streaming the raw video another way.
 *
 * Exactly one of videoUrl/youtubeVideoId should be non-null; if both are,
 * the GitHub-hosted file takes priority.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    title: String,
    videoUrl: String?,
    youtubeVideoId: String?,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize()) {
            when {
                !videoUrl.isNullOrBlank() -> ExoVideoPlayer(
                    videoUrl = videoUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                )
                !youtubeVideoId.isNullOrBlank() -> YouTubeEmbedPlayer(
                    videoId = youtubeVideoId,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                )
                else -> Text("لا يوجد فيديو متاح لهذا الدرس", modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ExoVideoPlayer(videoUrl: String, modifier: Modifier = Modifier) {
    // A dedicated player instance for this screen -- deliberately separate
    // from the background-audio PlayerController/PlaybackService, since
    // video needs a visible surface and a simpler "stop when you leave the
    // screen" lifecycle rather than a persistent background session.
    androidx.compose.runtime.key(videoUrl) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val exoPlayer = androidx.compose.runtime.remember(videoUrl) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(videoUrl))
                prepare()
                playWhenReady = true
            }
        }

        DisposableEffect(Unit) {
            onDispose { exoPlayer.release() }
        }

        AndroidView(
            modifier = modifier,
            factory = {
                PlayerView(it).apply { player = exoPlayer }
            },
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeEmbedPlayer(videoId: String, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webChromeClient = WebChromeClient()
                loadUrl("https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1")
            }
        },
    )
}
