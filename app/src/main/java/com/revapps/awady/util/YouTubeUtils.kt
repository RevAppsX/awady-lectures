package com.revapps.awady.util

private val YOUTUBE_ID_REGEX = Regex(
    "(?:youtube\\.com/(?:watch\\?v=|shorts/|live/)|youtu\\.be/)([a-zA-Z0-9_-]{11})"
)

/**
 * Extracts the 11-character video id from a youtube.com/watch, youtu.be,
 * /shorts/, or /live/ URL. Returns null if the URL is blank or doesn't
 * look like a YouTube link -- callers use this to decide whether a
 * "watch on YouTube" affordance should show at all for a given lecture.
 */
fun youtubeVideoId(url: String): String? {
    if (url.isBlank()) return null
    return YOUTUBE_ID_REGEX.find(url)?.groupValues?.get(1)
}

/** YouTube's stable, long-standing thumbnail URL convention. hqdefault is
 * available for effectively every uploaded video, unlike maxresdefault
 * which isn't always present for older/lower-resolution uploads. */
fun youtubeThumbnailUrl(videoId: String): String =
    "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
