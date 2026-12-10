package uk.ac.tees.mad.votecampus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uk.ac.tees.mad.votecampus.data.model.Poll
import uk.ac.tees.mad.votecampus.data.model.VoteCount
import uk.ac.tees.mad.votecampus.data.repository.VoteRepository

sealed class ResultsState {
    object Loading : ResultsState()
    data class Ready(val poll: Poll, val counts: List<VoteCount>, val total: Int) : ResultsState()
    data class Error(val message: String) : ResultsState()
}

class ResultsViewModel : ViewModel() {

    private val repo = VoteRepository()

    private val _state = MutableStateFlow<ResultsState>(ResultsState.Loading)
    val state: StateFlow<ResultsState> = _state.asStateFlow()

    fun load(pollId: String) {
        viewModelScope.launch {
            try {
                val poll = repo.getPoll(pollId) ?: run {
                    _state.value = ResultsState.Error("Poll not found")
                    return@launch
                }
                repo.getPollResults(pollId).collect { counts ->
                    _state.value = ResultsState.Ready(poll, counts, counts.sumOf { it.count })
                }
            } catch (e: Exception) {
                _state.value = ResultsState.Error(e.message ?: "Failed to load")
            }
        }
    }
}
