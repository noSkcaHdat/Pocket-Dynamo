package com.pocketdynamo

import android.app.Application
import androidx.work.*
import com.pocketdynamo.data.datastore.UserPreferencesDataStore
import com.pocketdynamo.data.db.AppDatabase
import com.pocketdynamo.data.repository.MockScoreRepository
import com.pocketdynamo.data.repository.ReminderRepository
import com.pocketdynamo.data.repository.TaskRepository
import com.pocketdynamo.notifications.AlarmScheduler
import com.pocketdynamo.notifications.DailyStreakWorker
import com.pocketdynamo.notifications.NotificationHelper
import com.pocketdynamo.ui.widget.PocketDynamoWidget
import com.pocketdynamo.util.WorkoutSeeder
import com.pocketdynamo.util.WorkoutTimePatcher
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

class PocketDynamoApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val reminderRepository by lazy { ReminderRepository(database.reminderDao()) }
    val taskRepository by lazy { TaskRepository(database.taskDao()) }
    val userPreferences by lazy { UserPreferencesDataStore(this) }
    val mockScoreRepository by lazy { MockScoreRepository(database.mockScoreDao()) }
    val alarmScheduler by lazy { AlarmScheduler(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        CoroutineScope(Dispatchers.IO).launch {
            WorkoutSeeder.seedIfNeeded(taskRepository, userPreferences)
            WorkoutTimePatcher.patchIfNeeded(taskRepository, userPreferences, alarmScheduler)
            PocketDynamoWidget().updateAll(this@PocketDynamoApp)
        }
        scheduleDailyStreakWorker()
    }

    private fun scheduleDailyStreakWorker() {
        val delay = ChronoUnit.MILLIS.between(
            LocalDateTime.now(),
            LocalDateTime.now().toLocalDate().plusDays(1).atStartOfDay()
        )
        val request = PeriodicWorkRequestBuilder<DailyStreakWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(false).build())
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_streak_check",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
