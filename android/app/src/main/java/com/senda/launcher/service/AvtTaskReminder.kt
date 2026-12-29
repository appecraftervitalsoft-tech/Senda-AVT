package com.senda.launcher.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.senda.launcher.MainActivity
import com.senda.launcher.R
import com.senda.launcher.ui.AvtBranch
import com.senda.launcher.ui.parseTimeToMinutes
import java.util.Calendar

object AvtTaskReminder {
    const val CHANNEL_ID = "senda_avt_reminders"
    const val EXTRA_BRANCH_ID = "extra_branch_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_TIME = "extra_time"

    fun ensureChannel(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "Recordatorios de Divergencias",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Avisos 15 minutos antes de cada tarea"
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleReminder(context: Context, branch: AvtBranch) {
        if (!branch.notifyBefore15 || branch.completed) {
            cancelReminder(context, branch.id)
            return
        }
        try {
            ensureChannel(context)
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val totalMins = parseTimeToMinutes(branch.time)
            val targetHour = totalMins / 60
            val targetMin = totalMins % 60

            val now = Calendar.getInstance()
            val trigger = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, targetHour)
                set(Calendar.MINUTE, targetMin)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, -15)
            }
            if (trigger.timeInMillis <= now.timeInMillis + 15_000L) {
                trigger.add(Calendar.DAY_OF_YEAR, 1)
            }

            val pi = buildPendingIntent(context, branch.id, branch.title, branch.time)
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger.timeInMillis, pi)
        } catch (_: Throwable) {
        }
    }

    fun cancelReminder(context: Context, branchId: String) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, AvtReminderReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                requestCodeFor(branchId),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            ) ?: return
            am.cancel(pi)
            pi.cancel()
        } catch (_: Throwable) {
        }
    }

    private fun requestCodeFor(branchId: String): Int =
        (branchId.hashCode() and 0x7FFFFFFF).coerceAtLeast(1)

    private fun buildPendingIntent(
        context: Context,
        branchId: String,
        title: String,
        time: String
    ): PendingIntent {
        val intent = Intent(context, AvtReminderReceiver::class.java).apply {
            putExtra(EXTRA_BRANCH_ID, branchId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_TIME, time)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCodeFor(branchId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class AvtReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        if (!AvtTaskReminder.hasNotificationPermission(context)) return
        try {
            AvtTaskReminder.ensureChannel(context)
            val branchId = intent.getStringExtra(AvtTaskReminder.EXTRA_BRANCH_ID) ?: "avt"
            val title = intent.getStringExtra(AvtTaskReminder.EXTRA_TITLE) ?: "Divergencia temporal"
            val time = intent.getStringExtra(AvtTaskReminder.EXTRA_TIME) ?: ""

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                branchId.hashCode() and 0x7FFFFFFF,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val notifBuilder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(context, AvtTaskReminder.CHANNEL_ID)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(context)
            }
            val notification = notifBuilder
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(if (time.isNotBlank()) "En 15 min · $time" else "Recordatorio en 15 min")
                .setContentText(title)
                .setAutoCancel(true)
                .setContentIntent(openPending)
                .build()

            nm.notify(branchId.hashCode() and 0x7FFFFFFF, notification)
        } catch (_: Throwable) {
        }
    }
}
