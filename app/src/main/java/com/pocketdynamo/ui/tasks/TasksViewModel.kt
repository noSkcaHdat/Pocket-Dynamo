package com.pocketdynamo.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pocketdynamo.data.datastore.UserPreferencesDataStore
import com.pocketdynamo.data.repository.TaskRepository
import com.pocketdynamo.domain.model.Priority
import com.pocketdynamo.domain.model.Task
import com.pocketdynamo.domain.usecase.UpdateStreakUseCase
import com.pocketdynamo.notifications.AlarmScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now()
) {
    val completedCount: Int = tasks.count { it.completed }
    val totalCount: Int = tasks.size
    val productivityPercent: Int = if (totalCount > 0) (completedCount * 100) / totalCount else -1
}

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(
    private val repository: TaskRepository,
    private val prefs: UserPreferencesDataStore,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {
    private val streakUseCase = UpdateStreakUseCase(prefs)
    private val _selectedDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<TasksUiState> = _selectedDate.flatMapLatest { date ->
        repository.getTasksForDate(date).map { tasks ->
            TasksUiState(tasks = tasks, selectedDate = date)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TasksUiState())

    fun selectDate(date: LocalDate) { _selectedDate.value = date }

    fun addTask(title: String, priority: Priority = Priority.MEDIUM, dueTime: LocalTime? = null) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val task = Task(
                title = title.trim(),
                dueDate = _selectedDate.value,
                priority = priority,
                dueTime = dueTime
            )
            val id = repository.save(task).toInt()
            if (dueTime != null) {
                alarmScheduler.scheduleTaskAlarm(id, title.trim(), _selectedDate.value, dueTime)
            }
        }
    }

    fun toggleCompleted(task: Task) {
        viewModelScope.launch {
            val nowComplete = !task.completed
            repository.setCompleted(task.id, nowComplete)
            if (nowComplete) {
                streakUseCase.onTaskCompleted()
                alarmScheduler.cancelTaskAlarm(task.id)
            }
        }
    }

    fun delete(task: Task) {
        viewModelScope.launch {
            alarmScheduler.cancelTaskAlarm(task.id)
            repository.delete(task)
        }
    }

    companion object {
        fun factory(
            repository: TaskRepository,
            prefs: UserPreferencesDataStore,
            alarmScheduler: AlarmScheduler
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TasksViewModel(repository, prefs, alarmScheduler) as T
        }
    }
}
