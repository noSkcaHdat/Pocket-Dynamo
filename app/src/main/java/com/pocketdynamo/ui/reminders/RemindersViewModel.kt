package com.pocketdynamo.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pocketdynamo.data.repository.ReminderRepository
import com.pocketdynamo.domain.model.Reminder
import com.pocketdynamo.notifications.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RemindersViewModel(
    private val repository: ReminderRepository,
    private val scheduler: AlarmScheduler
) : ViewModel() {

    val reminders: StateFlow<List<Reminder>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleEnabled(reminder: Reminder) {
        viewModelScope.launch {
            val updated = reminder.copy(enabled = !reminder.enabled)
            repository.save(updated)
            if (updated.enabled) scheduler.schedule(updated) else scheduler.cancel(updated)
        }
    }

    fun delete(reminder: Reminder) {
        viewModelScope.launch {
            scheduler.cancel(reminder)
            repository.delete(reminder)
        }
    }

    companion object {
        fun factory(repository: ReminderRepository, scheduler: AlarmScheduler): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    RemindersViewModel(repository, scheduler) as T
            }
    }
}
