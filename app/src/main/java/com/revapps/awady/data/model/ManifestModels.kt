package com.revapps.awady.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ManifestDto(
    @SerialName("manifest_version") val manifestVersion: Int = 1,
    @SerialName("updated_at") val updatedAt: String = "",
    val lectures: List<LectureDto> = emptyList(),
)

@Serializable
data class LectureDto(
    val id: String,
    @SerialName("asset_filename") val assetFilename: String,
    val titles: Map<String, String> = emptyMap(),
    val url: String,
    @SerialName("source_url") val sourceUrl: String = "",
    @SerialName("video_url") val videoUrl: String = "",
    val enabled: Boolean = true,
    val sha256: String,
    @SerialName("size_bytes") val sizeBytes: Long,
    @SerialName("duration_sec") val durationSec: Int,
    @SerialName("date_added") val dateAdded: String,
    @SerialName("meta_version") val metaVersion: String,
    val category: List<String> = emptyList(),
    val keywords: List<String> = emptyList(),
    val topics: List<TopicDto> = emptyList(),
) {
    /** Preferred display title: Arabic first, then whatever else is present,
     * then the technical filename as a last resort so the UI never shows
     * a blank title. */
    val displayTitle: String
        get() = titles["ar"] ?: titles.values.firstOrNull() ?: assetFilename
}

@Serializable
data class TopicDto(
    val t: Int,
    val label: String,
    val keywords: List<String> = emptyList(),
)
