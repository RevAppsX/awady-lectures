package com.revapps.awady.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lectures")
data class LectureEntity(
    @PrimaryKey val id: String,
    val assetFilename: String,
    val title: String,
    val titleNormalized: String,
    val url: String,
    val sourceUrl: String,
    val videoUrl: String = "",
    val isEnabled: Boolean = true,
    val sha256: String,
    val sizeBytes: Long,
    val durationSec: Int,
    val dateAdded: String,
    val metaVersion: String,
    val categoryBlob: String,
    val keywordsBlob: String,
    val keywordsNormalized: String,
    val isDownloaded: Boolean = false,
    val localPath: String? = null,
    val lastPositionMs: Long = 0,
    val isFavorite: Boolean = false,
    val isRemoved: Boolean = false,
) {
    /** A youtube.com/watch?v=... video id extracted from sourceUrl, or null
     * if sourceUrl is empty/not a recognizable YouTube link. */
    val sourceVideoId: String?
        get() = com.revapps.awady.util.youtubeVideoId(sourceUrl)

    /** True when there's any video to show at all -- either a GitHub-hosted
     * file (preferred: no ads, works once downloaded) or a YouTube source. */
    val hasWatchableVideo: Boolean
        get() = videoUrl.isNotBlank() || sourceVideoId != null
}
