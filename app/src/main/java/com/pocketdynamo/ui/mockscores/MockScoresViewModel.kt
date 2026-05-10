package com.pocketdynamo.ui.mockscores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pocketdynamo.data.repository.MockScoreRepository
import com.pocketdynamo.domain.model.MockScore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class MockScoresViewModel(private val repository: MockScoreRepository) : ViewModel() {

    val scores: StateFlow<List<MockScore>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addScore(date: LocalDate, varc: Int, dilr: Int, qa: Int, notes: String) {
        viewModelScope.launch {
            repository.insert(MockScore(date = date, varc = varc, dilr = dilr, qa = qa, notes = notes))
        }
    }

    fun delete(score: MockScore) {
        viewModelScope.launch { repository.delete(score) }
    }

    companion object {
        fun factory(repository: MockScoreRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MockScoresViewModel(repository) as T
        }
    }
}
