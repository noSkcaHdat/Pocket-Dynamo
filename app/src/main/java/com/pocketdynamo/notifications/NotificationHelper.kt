package com.pocketdynamo.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.pocketdynamo.MainActivity
import com.pocketdynamo.R
import com.pocketdynamo.domain.model.ReminderType

object NotificationHelper {

    const val CHANNEL_WORKOUT    = "reminders_workout"
    const val CHANNEL_MOTIVATION = "reminders_motivation"
    const val CHANNEL_CUSTOM     = "reminders_custom"

    const val EXTRA_REMINDER_ID   = "reminder_id"
    const val EXTRA_REMINDER_TYPE = "reminder_type"

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()

        fun makeChannel(id: String, name: String, desc: String, sound: Uri) =
            NotificationChannel(id, name, NotificationManager.IMPORTANCE_HIGH).apply {
                description = desc
                enableVibration(true)
                setSound(sound, audioAttrs)
            }

        nm.createNotificationChannel(makeChannel(
            CHANNEL_WORKOUT, "Workout Reminders", "Gym and workout reminders",
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ))
        nm.createNotificationChannel(makeChannel(
            CHANNEL_MOTIVATION, "Motivation Reminders", "Daily motivation reminders",
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ))
        nm.createNotificationChannel(makeChannel(
            CHANNEL_CUSTOM, "Custom Reminders", "Custom personal reminders",
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        ))
    }

    fun channelFor(type: ReminderType) = when (type) {
        ReminderType.WORKOUT    -> CHANNEL_WORKOUT
        ReminderType.MOTIVATION -> CHANNEL_MOTIVATION
        ReminderType.CUSTOM     -> CHANNEL_CUSTOM
    }

    fun buildNotification(
        context: Context,
        reminderId: Int,
        title: String,
        body: String,
        type: ReminderType = ReminderType.CUSTOM
    ): android.app.Notification {
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        val tapPending = PendingIntent.getActivity(
            context, reminderId, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val typeEmoji = when (type) {
            ReminderType.WORKOUT    -> "💪"
            ReminderType.MOTIVATION -> "🔥"
            ReminderType.CUSTOM     -> "⏰"
        }

        return NotificationCompat.Builder(context, channelFor(type))
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("$typeEmoji $title")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(tapPending)
            .setAutoCancel(true)
            .addAction(0, "5 min",  snoozeIntent(context, reminderId, 5,  type))
            .addAction(0, "15 min", snoozeIntent(context, reminderId, 15, type))
            .addAction(0, "1 hr",   snoozeIntent(context, reminderId, 60, type))
            .build()
    }

    private fun snoozeIntent(context: Context, reminderId: Int, minutes: Int, type: ReminderType): PendingIntent {
        val intent = Intent(context, SnoozeReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_REMINDER_TYPE, type.name)
            putExtra(SnoozeReceiver.EXTRA_SNOOZE_MINUTES, minutes)
        }
        return PendingIntent.getBroadcast(
            context, reminderId * 100 + minutes, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
