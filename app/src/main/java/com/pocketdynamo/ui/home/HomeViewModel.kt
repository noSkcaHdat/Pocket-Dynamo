package com.pocketdynamo.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pocketdynamo.data.datastore.UserPreferencesDataStore
import com.pocketdynamo.data.repository.ReminderRepository
import com.pocketdynamo.data.repository.TaskRepository
import com.pocketdynamo.domain.model.Reminder
import com.pocketdynamo.domain.model.Task
import kotlinx.coroutines.flow.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class DayStat(
    val date: LocalDate,
    val completed: Int,
    val total: Int
) {
    val percent: Int = if (total > 0) (completed * 100) / total else 0
    val isToday: Boolean = date == LocalDate.now()
}

data class HomeUiState(
    val completedToday: Int = 0,
    val totalToday: Int = 0,
    val nextReminder: Reminder? = null,
    val streakCount: Int = 0,
    val quote: String = "",
    val weekStats: List<DayStat> = emptyList()
)

class HomeViewModel(
    taskRepository: TaskRepository,
    reminderRepository: ReminderRepository,
    preferences: UserPreferencesDataStore,
    quote: String
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        taskRepository.getCompletedCountForDate(LocalDate.now()),
        taskRepository.getTotalCountForDate(LocalDate.now()),
        reminderRepository.getAll(),
        preferences.streakCount,
        taskRepository.getAll()
    ) { completed, total, reminders, streak, allTasks ->
        val next = reminders.filter { it.enabled }.minByOrNull { it.time }
        HomeUiState(
            completedToday = completed,
            totalToday = total,
            nextReminder = next,
            streakCount = streak,
            quote = quote,
            weekStats = buildWeekStats(allTasks)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    private fun buildWeekStats(allTasks: List<Task>): List<DayStat> {
        val weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val byDate = allTasks.groupBy { it.dueDate }
        return (0..6).map { offset ->
            val day = weekStart.plusDays(offset.toLong())
            val tasks = byDate[day] ?: emptyList()
            DayStat(day, tasks.count { it.completed }, tasks.size)
        }
    }

    companion object {
        fun factory(
            taskRepository: TaskRepository,
            reminderRepository: ReminderRepository,
            preferences: UserPreferencesDataStore,
            quote: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HomeViewModel(taskRepository, reminderRepository, preferences, quote) as T
        }
    }
}
