package com.revapps.awady.data.repository

import androidx.room.withTransaction
import com.revapps.awady.data.local.AppDatabase
import com.revapps.awady.data.local.LectureEntity
import com.revapps.awady.data.local.LectureTopicEntity
import com.revapps.awady.data.model.LectureDto
import com.revapps.awady.data.remote.ManifestApiClient
import com.revapps.awady.util.normalizeArabic

data class SyncResult(val newCount: Int, val metaUpdatedCount: Int, val totalCount: Int)

class ManifestSyncRepository(
    private val db: AppDatabase,
    private val api: ManifestApiClient = ManifestApiClient(),
) {
    private val lectureDao = db.lectureDao()
    private val topicDao = db.lectureTopicDao()

    /**
     * Pulls manifest.json and reconciles it against the local database.
     *
     * Two different kinds of change are handled differently on purpose:
     * - A brand-new lecture id -> inserted, marked not-downloaded (the audio
     *   file itself is fetched separately by AudioDownloadManager, only when
     *   the user taps download / opens the lecture).
     * - An existing lecture whose metaVersion changed -> title/keywords/topics
     *   are refreshed in place WITHOUT touching the downloaded audio file.
     *   This is what lets you add or fix keywords for an already-published
     *   lecture without anyone re-downloading a large mp3, and without any
     *   Play Store update at all — the whole point of the manifest design.
     */
    suspend fun sync(): SyncResult {
        val remote = api.fetchManifest()
        val localVersions = lectureDao.getIdToMetaVersion()

        var newCount = 0
        var metaUpdatedCount = 0

        db.withTransaction {
            remote.lectures.forEach { entry ->
                val localVersion = localVersions[entry.id]
                val changed = localVersion == null || localVersion != entry.metaVersion

                when {
                    localVersion == null -> {
                        newCount++
                        lectureDao.upsert(entry.toEntity())
                    }
                    localVersion != entry.metaVersion -> {
                        metaUpdatedCount++
                        lectureDao.updateMetadataOnly(
                            id = entry.id,
                            title = entry.displayTitle,
                            titleNormalized = normalizeArabic(entry.displayTitle),
                            sourceUrl = entry.sourceUrl,
                            videoUrl = entry.videoUrl,
                            isEnabled = entry.enabled,
                            categoryBlob = entry.category.joinToString(" ، "),
                            keywordsBlob = entry.keywords.joinToString(" ، "),
                            keywordsNormalized = normalizeArabic(entry.keywords.joinToString(" ")),
                            metaVersion = entry.metaVersion,
                        )
                    }
                }

                if (changed) {
                    topicDao.deleteForLecture(entry.id)
                    if (entry.topics.isNotEmpty()) {
                        topicDao.insertAll(entry.topics.map { it.toEntity(entry.id) })
                    }
                }
            }
            lectureDao.markRemovedExcept(remote.lectures.map { it.id })
        }

        return SyncResult(newCount, metaUpdatedCount, remote.lectures.size)
    }

    private fun LectureDto.toEntity() = LectureEntity(
        id = id,
        assetFilename = assetFilename,
        title = displayTitle,
        titleNormalized = normalizeArabic(displayTitle),
        url = url,
        sourceUrl = sourceUrl,
        videoUrl = videoUrl,
        isEnabled = enabled,
        sha256 = sha256,
        sizeBytes = sizeBytes,
        durationSec = durationSec,
        dateAdded = dateAdded,
        metaVersion = metaVersion,
        categoryBlob = category.joinToString(" ، "),
        keywordsBlob = keywords.joinToString(" ، "),
        keywordsNormalized = normalizeArabic(keywords.joinToString(" ")),
    )

    private fun com.revapps.awady.data.model.TopicDto.toEntity(lectureId: String) = LectureTopicEntity(
        lectureId = lectureId,
        timestampSec = t,
        label = label,
        keywordsNormalized = normalizeArabic(keywords.joinToString(" ")),
    )
}
