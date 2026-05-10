package com.pocketdynamo.util

import com.pocketdynamo.data.datastore.UserPreferencesDataStore
import com.pocketdynamo.data.repository.TaskRepository
import com.pocketdynamo.notifications.AlarmScheduler
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime

object WorkoutTimePatcher {

    private val GYM_TIME = LocalTime.of(19, 30)

    suspend fun patchIfNeeded(
        repository: TaskRepository,
        prefs: UserPreferencesDataStore,
        alarmScheduler: AlarmScheduler
    ) {
        if (prefs.isWorkoutTimesPatched()) return
        val today = LocalDate.now()
        repository.getAll().first()
            .filter { task ->
                task.dueTime == null &&
                !task.completed &&
                !task.dueDate.isBefore(today) &&
                isGymTask(task.title)
            }
            .forEach { task ->
                val updated = task.copy(dueTime = GYM_TIME)
                repository.save(updated)
                alarmScheduler.scheduleTaskAlarm(updated.id, updated.title, updated.dueDate, GYM_TIME)
            }
        prefs.markWorkoutTimesPatched()
    }

    // Matches gym exercise tasks (contain set/rep notation) and warmup/cooldown markers
    private fun isGymTask(title: String): Boolean =
        title.contains("×") ||
        title.startsWith("🔥 Warmup") ||
        title.startsWith("🧘 Cooldown")
}
