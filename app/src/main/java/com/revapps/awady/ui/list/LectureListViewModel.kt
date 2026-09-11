package com.revapps.awady.ui.list

import com.revapps.awady.data.local.LectureDao
import com.revapps.awady.data.local.LectureEntity
import com.revapps.awady.data.repository.AudioDownloadManager
import com.revapps.awady.data.repository.ManifestSyncRepository
import com.revapps.awady.util.normalizeArabic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LectureListUiState(
    val lectures: List<LectureEntity> = emptyList(),
    val query: String = "",
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
)

/**
 * Plain state holder (not androidx.lifecycle.ViewModel) so it can be built
 * directly with the dependencies it needs, without a ViewModelProvider
 * .Factory. Its coroutine scope is cancelled manually from the screen's
 * DisposableEffect — see LectureListScreen.
 */
class LectureListViewModel(
    private val lectureDao: LectureDao,
    private val syncRepository: ManifestSyncRepository,
    private val downloadManager: AudioDownloadManager,
) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val query = MutableStateFlow("")
    private val isSyncing = MutableStateFlow(false)
    private val syncMessage = MutableStateFlow<String?>(null)

    private val lecturesFlow = query.flatMapLatest { q ->
        if (q.isBlank()) lectureDao.observeAll() else lectureDao.search(normalizeArabic(q))
    }

    val uiState = combine(
        lecturesFlow, query, isSyncing, syncMessage,
    ) { lectures, q, syncing, message ->
        LectureListUiState(lectures, q, syncing, message)
    }.stateIn(scope, SharingStarted.WhileSubscribed(5000), LectureListUiState())

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun refresh() {
        if (isSyncing.value) return
        scope.launch {
            isSyncing.value = true
            syncMessage.value = null
            try {
                val result = syncRepository.sync()
                syncMessage.value = if (result.newCount > 0) {
                    "تمت إضافة ${result.newCount} درساً جديداً"
                } else {
                    "لا يوجد جديد حالياً"
                }
            } catch (e: Exception) {
                syncMessage.value = "تعذّر التحديث، تحقق من الاتصال"
            } finally {
                isSyncing.value = false
            }
        }
    }

    fun download(lecture: LectureEntity) {
        scope.launch { downloadManager.download(lecture) }
    }

    fun toggleFavorite(lecture: LectureEntity) {
        scope.launch { lectureDao.setFavorite(lecture.id, !lecture.isFavorite) }
    }

    fun onCleared() {
        scope.cancel()
    }
}
