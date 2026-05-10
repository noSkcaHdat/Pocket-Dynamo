package com.pocketdynamo.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pocketdynamo.PocketDynamoApp
import com.pocketdynamo.data.datastore.UserPreferencesDataStore
import com.pocketdynamo.domain.model.ReminderType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_REMINDER_ID   = "reminder_id"
        const val EXTRA_TITLE         = "reminder_title"
        const val EXTRA_REMINDER_TYPE = "reminder_type"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getIntExtra(EXTRA_REMINDER_ID, -1)
        val title      = intent.getStringExtra(EXTRA_TITLE) ?: "Reminder"
        val typeName   = intent.getStringExtra(EXTRA_REMINDER_TYPE) ?: ReminderType.CUSTOM.name
        val type       = runCatching { ReminderType.valueOf(typeName) }.getOrDefault(ReminderType.CUSTOM)

        if (reminderId == -1) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app   = context.applicationContext as PocketDynamoApp
                val prefs = app.userPreferences
                val streak        = prefs.streakCount.first()
                val completedToday = app.taskRepository
                    .getTasksForDate(java.time.LocalDate.now())
                    .first()
                    .count { it.completed }

                val body = buildRichBody(streak, completedToday)

                val notification = NotificationHelper.buildNotification(
                    context    = context,
                    reminderId = reminderId,
                    title      = title,
                    body       = body,
                    type       = type
                )
                context.getSystemService(NotificationManager::class.java)
                    .notify(reminderId, notification)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun buildRichBody(streak: Int, completedToday: Int): String {
        val streakPart = if (streak > 0) "🔥 $streak day streak" else "Start your streak today"
        val taskPart   = if (completedToday > 0) "$completedToday tasks done today" else "No tasks completed yet"
        return "$streakPart · $taskPart"
    }
}
