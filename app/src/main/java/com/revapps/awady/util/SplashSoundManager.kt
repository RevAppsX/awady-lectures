package com.revapps.awady.util

import android.content.Context
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Adapted from the same mechanism used in the "نظام الطيبات" app: splash
 * sounds (splash1.mp3, splash2.mp3, ...) are hosted as GitHub Release
 * assets and downloaded once each, then a different one plays on each
 * app launch in rotation.
 *
 * Difference from the reference: that app bundles a bundled `R.raw.splash`
 * as a guaranteed first-launch/fallback sound. This app doesn't have one
 * yet, so if nothing has been downloaded (e.g. first launch before any
 * network call has completed, or the release has no assets yet), the
 * splash simply plays silently rather than referencing a resource that
 * doesn't exist. To match the reference app's behavior exactly, add an
 * audio file at res/raw/splash_fallback.mp3 and uncomment the fallback
 * block marked below.
 */
object SplashSoundManager {
    // Splash sounds live in their own release tag, separate from the
    // lecture-audio release -- change here if you host them elsewhere.
    private const val GITHUB_USER = "RevAppsX"
    private const val GITHUB_REPO = "awady-lectures"
    private const val SPLASH_RELEASE_TAG = "splash-v1"

    private var mediaPlayer: MediaPlayer? = null
    private var hasPlayedThisSession = false

    private fun splashAssetUrl(index: Int): String =
        "https://github.com/$GITHUB_USER/$GITHUB_REPO/releases/download/$SPLASH_RELEASE_TAG/splash$index.mp3"

    /** Downloads any not-yet-fetched splash1.mp3, splash2.mp3, ... in
     * sequence, stopping at the first one that isn't found (assumes
     * sequential numbering with no gaps). Safe to call on every launch --
     * already-downloaded files are never re-fetched. */
    fun downloadSplashAudiosAsync(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val splashesDir = File(context.filesDir, "splashes")
            if (!splashesDir.exists()) splashesDir.mkdirs()

            val prefs = context.getSharedPreferences("awady_splash_prefs", Context.MODE_PRIVATE)
            val maxDownloaded = prefs.getInt("max_splash_downloaded", 0)

            var currentAttempt = maxDownloaded + 1

            while (true) {
                try {
                    val connection = URL(splashAssetUrl(currentAttempt)).openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.instanceFollowRedirects = true
                    connection.connect()

                    if (connection.responseCode == 200 || connection.responseCode == 302) {
                        val file = File(splashesDir, "splash$currentAttempt.mp3")
                        connection.inputStream.use { input ->
                            file.outputStream().use { output -> input.copyTo(output) }
                        }
                        prefs.edit().putInt("max_splash_downloaded", currentAttempt).apply()
                        currentAttempt++
                    } else {
                        break // no more splash sounds found -- reached the end
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    break
                }
            }
        }
    }

    fun playSplashSound(context: Context) {
        if (hasPlayedThisSession) return

        val prefs = context.getSharedPreferences("awady_splash_prefs", Context.MODE_PRIVATE)
        val maxDownloaded = prefs.getInt("max_splash_downloaded", 0)
        val playIndex = prefs.getInt("current_splash_index", 1)

        if (maxDownloaded == 0) {
            // Nothing downloaded yet (e.g. very first launch, before any
            // network call has completed). Plays silently rather than
            // referencing a bundled resource that doesn't exist.
            //
            // To match the reference app exactly, add res/raw/splash_fallback.mp3
            // and uncomment:
            // try {
            //     mediaPlayer = MediaPlayer.create(context.applicationContext, R.raw.splash_fallback)
            //     mediaPlayer?.setOnCompletionListener { stopAndRelease() }
            //     mediaPlayer?.start()
            //     hasPlayedThisSession = true
            // } catch (e: Exception) { e.printStackTrace() }
            return
        }

        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer()
                val index = playIndex.coerceIn(1, maxDownloaded)
                val file = File(context.filesDir, "splashes/splash$index.mp3")
                if (file.exists()) {
                    mediaPlayer?.setDataSource(file.absolutePath)
                } else {
                    mediaPlayer = null
                    return
                }
                mediaPlayer?.setOnCompletionListener { stopAndRelease() }
                mediaPlayer?.prepare()
            }

            if (mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
                hasPlayedThisSession = true

                val nextIndex = if (playIndex >= maxDownloaded) 1 else playIndex + 1
                prefs.edit().putInt("current_splash_index", nextIndex).apply()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopAndRelease() {
        mediaPlayer?.apply {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
    }

    fun cleanup() {
        stopAndRelease()
        hasPlayedThisSession = false
    }
}
