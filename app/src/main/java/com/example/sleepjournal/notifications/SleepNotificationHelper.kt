package com.example.sleepjournal.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.sleepjournal.R

object SleepNotificationHelper {
    const val CHANNEL_ID = "bedtime_reminder"

    fun createNotificationChannel(context: Context){
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Напоминание о сне",
            NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Ежедневные напоминания о времени отхода к сну"
        }
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }
    fun showBedtimeNotification(context: Context) {

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationManager = NotificationManagerCompat.from(context)

        if (!notificationManager.areNotificationsEnabled()) {
            return
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_moon)
            .setContentTitle("Пора готовиться ко сну")
            .setContentText("Завтра новый день. Самое время отдохнуть.")
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }
}