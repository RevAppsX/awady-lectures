package com.revapps.awady.data.remote

import com.revapps.awady.data.model.ManifestDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Fetches manifest.json from jsdelivr's GitHub CDN mirror, falling back to
 * raw.githubusercontent.com if jsdelivr is unreachable.
 *
 * jsdelivr caches aggressively. After publishing a new manifest, hit
 *   https://purge.jsdelivr.net/gh/<user>/<repo>@main/manifest.json
 * once (the publishing pipeline does this automatically — see
 * awady_pipeline.py) so the CDN refreshes immediately instead of waiting
 * out its cache TTL.
 */
class ManifestApiClient(
    private val primaryUrl: String = "https://cdn.jsdelivr.net/gh/RevAppsX/awady-lectures@main/manifest.json",
    private val fallbackUrl: String = "https://raw.githubusercontent.com/RevAppsX/awady-lectures/main/manifest.json",
) {
    private val client = OkHttpClient.Builder().build()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchManifest(): ManifestDto = withContext(Dispatchers.IO) {
        val body = fetchBody(primaryUrl) ?: fetchBody(fallbackUrl)
            ?: throw IllegalStateException("Could not reach manifest.json from either source")
        json.decodeFromString(ManifestDto.serializer(), body)
    }

    private fun fetchBody(url: String): String? = try {
        val request = Request.Builder().url(url).header("Cache-Control", "no-cache").build()
        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) response.body?.string() else null
        }
    } catch (e: Exception) {
        null
    }
}
