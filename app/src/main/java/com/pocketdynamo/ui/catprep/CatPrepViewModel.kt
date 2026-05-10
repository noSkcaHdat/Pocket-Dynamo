package com.pocketdynamo.ui.catprep

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pocketdynamo.data.datastore.UserPreferencesDataStore
import com.pocketdynamo.domain.model.Subject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class CatPrepUiState(
    val varcMins: Int = 0,
    val dilrMins: Int = 0,
    val qaMins: Int = 0,
    val activeSubject: Subject? = null,
    val elapsedSeconds: Int = 0
)

class CatPrepViewModel(private val prefs: UserPreferencesDataStore) : ViewModel() {

    private val _state = MutableStateFlow(CatPrepUiState())
    val uiState: StateFlow<CatPrepUiState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var sessionSeconds = 0

    init {
        viewModelScope.launch { resetIfNewDay() }
        viewModelScope.launch {
            combine(prefs.catVarcMins, prefs.catDilrMins, prefs.catQaMins)
            { varc, dilr, qa -> Triple(varc, dilr, qa) }
                .collect { (v, d, q) ->
                    _state.update { it.copy(varcMins = v, dilrMins = d, qaMins = q) }
                }
        }
    }

    private suspend fun resetIfNewDay() {
        if (prefs.getCatStudyDate() != LocalDate.now().toString()) {
            prefs.resetCatStudy()
        }
    }

    fun toggleTimer(subject: Subject) {
        if (_state.value.activeSubject == subject) {
            stopTimer()
        } else {
            stopTimer()
            sessionSeconds = 0
            _state.update { it.copy(activeSubject = subject, elapsedSeconds = 0) }
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000)
                    sessionSeconds++
                    _state.update { it.copy(elapsedSeconds = sessionSeconds) }
                }
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel(); timerJob = null
        val subject = _state.value.activeSubject ?: return
        val mins = sessionSeconds / 60
        if (mins > 0) {
            viewModelScope.launch {
                prefs.addCatMinutes(
                    varc = if (subject == Subject.VARC) mins else 0,
                    dilr = if (subject == Subject.DILR) mins else 0,
                    qa   = if (subject == Subject.QA)   mins else 0
                )
            }
        }
        sessionSeconds = 0
        _state.update { it.copy(activeSubject = null, elapsedSeconds = 0) }
    }

    override fun onCleared() { stopTimer() }

    companion object {
        fun factory(prefs: UserPreferencesDataStore): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    CatPrepViewModel(prefs) as T
            }
    }
}
