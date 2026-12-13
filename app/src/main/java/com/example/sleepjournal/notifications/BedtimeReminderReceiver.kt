package com.example.sleepjournal.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BedtimeReminderReceiver: BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != BedtimeAlarmScheduler.ACTION_BEDTIME_REMINDER) {
            return
        }

        val prefs = context.getSharedPreferences(
            "app_settings",
            Context.MODE_PRIVATE
        )

        val isEnabled = prefs.getBoolean(
            "bedtime_reminder_enabled",
            false
        )

        if (!isEnabled) return

        val bedtimeMinutes = prefs.getInt(
            "bedtime_minutes",
            1380
        )

        SleepNotificationHelper.showBedtimeNotification(context)

        BedtimeAlarmScheduler.schedule(context, bedtimeMinutes)
    }
}