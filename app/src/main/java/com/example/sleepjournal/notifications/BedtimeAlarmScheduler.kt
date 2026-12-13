package com.example.sleepjournal.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object BedtimeAlarmScheduler {
    const val ACTION_BEDTIME_REMINDER = "ccom.example.sleepjournal.notifications.ACTION_BEDTIME_REMINDER"

    private const val REQUEST_CODE = 1002

    private  fun getPendingIntent(context: Context): PendingIntent{
        val intent = Intent(context, BedtimeReminderReceiver::class.java).apply { action = ACTION_BEDTIME_REMINDER }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    }
    public fun schedule(context: Context, bedtimeMinutes:Int){
        val alarmManager = context.getSystemService(AlarmManager::class.java)

        val now = System.currentTimeMillis()

        val alarmTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, bedtimeMinutes / 60)
            set(Calendar.MINUTE, bedtimeMinutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= now) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
    }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            alarmTime.timeInMillis,
            getPendingIntent(context)
        )
}
    public  fun cancel(context: Context){
    val alarmManager = context.getSystemService(AlarmManager::class.java)
    alarmManager.cancel(getPendingIntent(context))}
}