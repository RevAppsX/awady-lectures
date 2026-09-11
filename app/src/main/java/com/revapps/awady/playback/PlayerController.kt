package com.revapps.awady.playback

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class PlaybackUiState(
    val currentLectureId: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
)

class PlayerController(private val context: Context) {
    private var controller: MediaController? = null
    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.value = _state.value.copy(isPlaying = isPlaying)
        }

        override fun onEvents(player: Player, events: Player.Events) {
            _state.value = _state.value.copy(
                positionMs = player.currentPosition,
                durationMs = player.duration.coerceAtLeast(0),
            )
        }
    }

    fun connect(onReady: () -> Unit = {}) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            controller = future.get().also { it.addListener(listener) }
            onReady()
        }, MoreExecutors.directExecutor())
    }

    fun playLecture(lectureId: String, uri: String, title: String, startPositionMs: Long = 0) {
        val item = MediaItem.Builder()
            .setMediaId(lectureId)
            .setUri(uri)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(title).build())
            .build()
        controller?.apply {
            setMediaItem(item, startPositionMs)
            prepare()
            play()
        }
        _state.value = _state.value.copy(currentLectureId = lectureId)
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
    }

    fun togglePlayPause() {
        controller?.apply { if (isPlaying) pause() else play() }
    }

    fun currentPositionMs(): Long = controller?.currentPosition ?: 0

    fun release() {
        controller?.release()
        controller = null
    }
}
