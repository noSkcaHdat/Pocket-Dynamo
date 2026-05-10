package com.pocketdynamo.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.pocketdynamo.domain.model.Frequency
import com.pocketdynamo.domain.model.Reminder
import com.pocketdynamo.domain.model.ReminderType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    companion object {
        const val TASK_ALARM_OFFSET = 100_000
    }

    fun schedule(reminder: Reminder) {
        if (!reminder.enabled) return

        val now = LocalDateTime.now()
        var triggerAt = LocalDateTime.now()
            .withHour(reminder.time.hour)
            .withMinute(reminder.time.minute)
            .withSecond(0)
            .withNano(0)

        if (!triggerAt.isAfter(now)) triggerAt = triggerAt.plusDays(1)

        val triggerMs = triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val pending = buildPendingIntent(reminder)

        if (alarmManager.canScheduleExactAlarms()) {
            when (reminder.frequency) {
                Frequency.ONCE -> alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerMs, pending
                )
                Frequency.DAILY, Frequency.WEEKLY -> alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerMs,
                    if (reminder.frequency == Frequency.DAILY) AlarmManager.INTERVAL_DAY
                    else AlarmManager.INTERVAL_DAY * 7,
                    pending
                )
            }
        } else {
            alarmManager.setWindow(
                AlarmManager.RTC_WAKEUP, triggerMs,
                AlarmManager.INTERVAL_FIFTEEN_MINUTES, pending
            )
        }
    }

    fun cancel(reminder: Reminder) {
        alarmManager.cancel(buildPendingIntent(reminder))
    }

    fun scheduleSnooze(reminderId: Int, title: String, reminderType: String, minutes: Int) {
        val triggerMs = System.currentTimeMillis() + minutes * 60_000L
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminderId)
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_REMINDER_TYPE, reminderType)
        }
        val pending = PendingIntent.getBroadcast(
            context, reminderId + minutes, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pending)
    }

    fun scheduleTaskAlarm(taskId: Int, title: String, date: LocalDate, time: LocalTime) {
        val triggerAt = LocalDateTime.of(date, time).minusMinutes(30)
        if (!triggerAt.isAfter(LocalDateTime.now())) return
        val triggerMs = triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, TASK_ALARM_OFFSET + taskId)
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_REMINDER_TYPE, ReminderType.CUSTOM.name)
        }
        val pending = PendingIntent.getBroadcast(
            context, TASK_ALARM_OFFSET + taskId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pending)
        } else {
            alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerMs,
                AlarmManager.INTERVAL_FIFTEEN_MINUTES, pending)
        }
    }

    fun cancelTaskAlarm(taskId: Int) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, TASK_ALARM_OFFSET + taskId, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) alarmManager.cancel(pending)
    }

    private fun buildPendingIntent(reminder: Reminder): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderReceiver.EXTRA_TITLE, reminder.title)
            putExtra(ReminderReceiver.EXTRA_REMINDER_TYPE, reminder.type.name)
        }
        return PendingIntent.getBroadcast(
            context, reminder.id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
