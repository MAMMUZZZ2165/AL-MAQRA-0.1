package com.example.core

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

object AlMaqraNotificationManager {
    const val CHANNEL_CLASSES = "al_maqra_classes"
    const val CHANNEL_GROUPS = "al_maqra_groups"
    const val CHANNEL_REMINDERS = "al_maqra_reminders"

    private const val REMINDER_REQUEST_CODE = 4041

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val classesChannel = NotificationChannel(
            CHANNEL_CLASSES,
            "Live Classes & Academy Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Live Qur'an class schedules, enrollment approvals, and official academy announcements."
        }

        val groupsChannel = NotificationChannel(
            CHANNEL_GROUPS,
            "Halaqah Groups & Messages",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Updates, voice notes, and teacher feedback from your Halaqah circles."
        }

        val remindersChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Daily Qur'an Wird Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Gentle daily reminders to maintain your Qur'an recitation streak."
        }

        manager.createNotificationChannels(listOf(classesChannel, groupsChannel, remindersChannel))
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        channelId: String = CHANNEL_CLASSES
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title.ifBlank { "AL MAQRA" })
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setColor(0xFF1A422F.toInt())
            .setAutoCancel(true)
            .setPriority(
                if (channelId == CHANNEL_REMINDERS) NotificationCompat.PRIORITY_DEFAULT
                else NotificationCompat.PRIORITY_HIGH
            )
            .setContentIntent(contentPendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun scheduleDailyQuranReminder(
        context: Context,
        hourOfDay: Int = 7,
        minute: Int = 0
    ) {
        createNotificationChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlMaqraReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, "AL MAQRA • Daily Qur'an Wird")
            putExtra(
                EXTRA_BODY,
                "Assalamu Alaikum! Take a few peaceful minutes today to recite the Holy Qur'an and continue your streak."
            )
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelDailyQuranReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlMaqraReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    const val EXTRA_TITLE = "extra_notif_title"
    const val EXTRA_BODY = "extra_notif_body"
}

class AlMaqraReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(AlMaqraNotificationManager.EXTRA_TITLE)
            ?: "AL MAQRA • Daily Qur'an Wird"
        val body = intent.getStringExtra(AlMaqraNotificationManager.EXTRA_BODY)
            ?: "Assalamu Alaikum! Your daily Qur'an recitation awaits — open AL MAQRA even offline."
        AlMaqraNotificationManager.showNotification(
            context = context,
            notificationId = 9001,
            title = title,
            body = body,
            channelId = AlMaqraNotificationManager.CHANNEL_REMINDERS
        )
    }
}
