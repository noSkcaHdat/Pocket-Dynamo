package com.pocketdynamo.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pocketdynamo.PocketDynamoApp
import com.pocketdynamo.domain.model.ReminderType

class SnoozeReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_SNOOZE_MINUTES = "snooze_minutes"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getIntExtra(NotificationHelper.EXTRA_REMINDER_ID, -1)
        val minutes    = intent.getIntExtra(EXTRA_SNOOZE_MINUTES, 5)
        val typeName   = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_TYPE)
            ?: ReminderType.CUSTOM.name

        if (reminderId == -1) return

        context.getSystemService(NotificationManager::class.java).cancel(reminderId)

        val app = context.applicationContext as PocketDynamoApp
        app.alarmScheduler.scheduleSnooze(
            reminderId   = reminderId,
            title        = "Snoozed reminder",
            reminderType = typeName,
            minutes      = minutes
        )
    }
}
