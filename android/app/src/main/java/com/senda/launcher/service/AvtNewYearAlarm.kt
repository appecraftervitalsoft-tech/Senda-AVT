package com.senda.launcher.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.senda.launcher.NewYearCelebrationActivity
import com.senda.launcher.R
import java.util.Calendar

object AvtNewYearAlarm {
    const val CHANNEL_ID = "senda_avt_new_year"
    const val ACTION_TRIGGER = "com.senda.launcher.action.NEW_YEAR_CELEBRATION"
    private const val REQUEST_CODE = 20270101
    private const val NOTIFICATION_ID = 20270101

    fun ensureChannel(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "Festejo de Año Nuevo",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Despierta la pantalla a las 00:00 del 1 de enero para el saludo de Miss Minutes"
                        lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun scheduleNext(context: Context) {
        try {
            ensureChannel(context)
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.MONTH, Calendar.JANUARY)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) {
                    add(Calendar.YEAR, 1)
                }
            }

            val intent = Intent(context, AvtNewYearReceiver::class.java).apply {
                action = ACTION_TRIGGER
            }
            val pi = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                am.canScheduleExactAlarms()
            } else {
                true
            }
            if (canExact) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pi)
            }
        } catch (_: Throwable) {
        }
    }

    @Suppress("DEPRECATION")
    fun triggerCelebrationNow(context: Context) {
        try {
            ensureChannel(context)
            val year = Calendar.getInstance().get(Calendar.YEAR)

            // Briefly wake screen hardware so lock-screen celebration lights up immediately
            try {
                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val wl = pm?.newWakeLock(
                    PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                        PowerManager.ACQUIRE_CAUSES_WAKEUP or
                        PowerManager.ON_AFTER_RELEASE,
                    "senda_avt:new_year_wake"
                )
                wl?.acquire(10_000L)
            } catch (_: Throwable) {
            }

            val activityIntent = Intent(context, NewYearCelebrationActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val fullScreenPi = PendingIntent.getActivity(
                context,
                REQUEST_CODE + 1,
                activityIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (AvtTaskReminder.hasNotificationPermission(context)) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                if (nm != null) {
                    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Notification.Builder(context, CHANNEL_ID)
                    } else {
                        Notification.Builder(context)
                    }
                    val notification = builder
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("¡Feliz Año Nuevo $year!")
                        .setContentText("Miss Minutes está festejando con fuegos artificiales")
                        .setCategory(Notification.CATEGORY_ALARM)
                        .setVisibility(Notification.VISIBILITY_PUBLIC)
                        .setAutoCancel(true)
                        .setContentIntent(fullScreenPi)
                        .setFullScreenIntent(fullScreenPi, true)
                        .build()
                    nm.notify(NOTIFICATION_ID, notification)
                }
            }

            // Attempt direct start as well (succeeds when screen is on or permitted by OEM)
            try {
                context.startActivity(activityIntent)
            } catch (_: Throwable) {
            }
        } catch (_: Throwable) {
        }
    }
}

class AvtNewYearReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        when (intent.action) {
            AvtNewYearAlarm.ACTION_TRIGGER -> {
                AvtNewYearAlarm.triggerCelebrationNow(context)
                AvtNewYearAlarm.scheduleNext(context)
            }
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                AvtNewYearAlarm.scheduleNext(context)
            }
        }
    }
}
