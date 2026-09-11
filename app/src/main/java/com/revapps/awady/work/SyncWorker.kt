package com.revapps.awady.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.revapps.awady.R
import com.revapps.awady.data.local.AppDatabase
import com.revapps.awady.data.repository.ManifestSyncRepository

class SyncWorker(
    appContext: android.content.Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val repository = ManifestSyncRepository(db)
        return try {
            val result = repository.sync()
            if (result.newCount > 0) notifyNewLectures(result.newCount)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun notifyNewLectures(count: Int) {
        val channelId = "awady_new_lectures"
        val manager = ContextCompat.getSystemService(applicationContext, NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager != null) {
            val channel = NotificationChannel(
                channelId,
                applicationContext.getString(R.string.notification_channel_new_lectures),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
            manager.createNotificationChannel(channel)
        }

        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(applicationContext.getString(R.string.notification_new_lectures_title))
            .setContentText(
                applicationContext.resources.getQuantityString(
                    R.plurals.notification_new_lectures_body, count, count,
                )
            )
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(1001, notification)
    }

    companion object {
        const val UNIQUE_WORK_NAME = "awady_periodic_sync"
    }
}
