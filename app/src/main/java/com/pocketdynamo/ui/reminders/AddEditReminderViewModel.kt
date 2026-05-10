package com.pocketdynamo.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pocketdynamo.data.repository.ReminderRepository
import com.pocketdynamo.domain.model.Frequency
import com.pocketdynamo.domain.model.Reminder
import com.pocketdynamo.domain.model.ReminderType
import com.pocketdynamo.notifications.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime

data class AddEditUiState(
    val title: String = "",
    val time: LocalTime = LocalTime.of(9, 0),
    val frequency: Frequency = Frequency.DAILY,
    val type: ReminderType = ReminderType.CUSTOM,
    val titleError: Boolean = false
)

class AddEditReminderViewModel(
    private val repository: ReminderRepository,
    private val scheduler: AlarmScheduler,
    private val reminderId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    init {
        if (reminderId != -1) {
            viewModelScope.launch {
                repository.getById(reminderId)?.let { reminder ->
                    _uiState.update {
                        it.copy(
                            title = reminder.title,
                            time = reminder.time,
                            frequency = reminder.frequency,
                            type = reminder.type
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = false) }
    fun onTimeChange(value: LocalTime) = _uiState.update { it.copy(time = value) }
    fun onFrequencyChange(value: Frequency) = _uiState.update { it.copy(frequency = value) }
    fun onTypeChange(value: ReminderType) = _uiState.update { it.copy(type = value) }

    fun save(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(titleError = true) }
            return
        }
        viewModelScope.launch {
            val reminder = Reminder(
                id = if (reminderId == -1) 0 else reminderId,
                title = state.title.trim(),
                time = state.time,
                frequency = state.frequency,
                type = state.type,
                enabled = true
            )
            val savedId = repository.save(reminder)
            scheduler.schedule(reminder.copy(id = if (reminderId == -1) savedId.toInt() else reminderId))
            onSuccess()
        }
    }

    companion object {
        fun factory(
            repository: ReminderRepository,
            scheduler: AlarmScheduler,
            reminderId: Int
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AddEditReminderViewModel(repository, scheduler, reminderId) as T
        }
    }
}
