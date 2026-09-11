package com.revapps.awady.data.repository

import android.content.Context
import com.revapps.awady.data.local.LectureDao
import com.revapps.awady.data.local.LectureEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

class AudioDownloadManager(
    private val context: Context,
    private val lectureDao: LectureDao,
) {
    private val client = OkHttpClient.Builder().build()

    private fun audioDir(): File =
        File(context.filesDir, "audio").apply { mkdirs() }

    fun localFileFor(lecture: LectureEntity): File =
        File(audioDir(), "${lecture.id}.mp3")

    suspend fun download(lecture: LectureEntity, onProgress: (Float) -> Unit = {}): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val target = localFileFor(lecture)
                val request = Request.Builder().url(lecture.url).build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("HTTP ${response.code}")
                    val body = response.body ?: error("Empty response body")
                    val total = body.contentLength().takeIf { it > 0 }
                    var written = 0L
                    body.byteStream().use { input ->
                        target.outputStream().use { output ->
                            val buffer = ByteArray(8 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                written += read
                                if (total != null) onProgress(written.toFloat() / total)
                            }
                        }
                    }
                }
                lectureDao.markDownloaded(lecture.id, target.absolutePath)
                target
            }
        }

    fun isDownloaded(lecture: LectureEntity): Boolean =
        lecture.isDownloaded && localFileFor(lecture).exists()
}
