package com.revapps.awady.ui.player

import com.revapps.awady.data.local.LectureDao
import com.revapps.awady.data.local.LectureEntity
import com.revapps.awady.data.local.LectureTopicDao
import com.revapps.awady.data.local.LectureTopicEntity
import com.revapps.awady.playback.PlaybackUiState
import com.revapps.awady.playback.PlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlayerUiState(
    val lecture: LectureEntity? = null,
    val topics: List<LectureTopicEntity> = emptyList(),
    val playback: PlaybackUiState = PlaybackUiState(),
)

class PlayerViewModel(
    private val lectureDao: LectureDao,
    private val topicDao: LectureTopicDao,
    private val playerController: PlayerController,
) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    fun load(lectureId: String) {
        scope.launch {
            val lecture = lectureDao.getById(lectureId) ?: return@launch
            _uiState.value = _uiState.value.copy(lecture = lecture)
            playerController.playLecture(
                lectureId = lecture.id,
                uri = lecture.localPath ?: lecture.url,
                title = lecture.title,
                startPositionMs = lecture.lastPositionMs,
            )
        }
        scope.launch {
            topicDao.observeForLecture(lectureId).collect { topics ->
                _uiState.value = _uiState.value.copy(topics = topics)
            }
        }
        scope.launch {
            playerController.state.collect { playback ->
                _uiState.value = _uiState.value.copy(playback = playback)
            }
        }
    }

    fun togglePlayPause() = playerController.togglePlayPause()

    fun seekToTopic(timestampSec: Int) {
        playerController.seekTo(timestampSec * 1000L)
    }

    /**
     * Saves the resume position before tearing down the scope. The save is
     * launched first and the scope is only cancelled once that specific job
     * completes, so the write isn't cut off by its own cleanup.
     */
    fun onCleared() {
        val lecture = _uiState.value.lecture
        val position = playerController.currentPositionMs()
        scope.launch {
            if (lecture != null) lectureDao.updatePosition(lecture.id, position)
        }.invokeOnCompletion {
            scope.cancel()
        }
    }
}
