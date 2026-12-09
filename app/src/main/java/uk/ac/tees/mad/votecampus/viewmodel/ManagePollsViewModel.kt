package uk.ac.tees.mad.votecampus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uk.ac.tees.mad.votecampus.data.model.Poll
import uk.ac.tees.mad.votecampus.data.repository.VoteRepository

sealed class ManageState {
    object Loading : ManageState()
    data class Ready(val polls: List<Poll>) : ManageState()
    data class Error(val message: String) : ManageState()
}

sealed class PollActionState {
    object Idle : PollActionState()
    object Working : PollActionState()
    object Done : PollActionState()
    data class Failed(val message: String) : PollActionState()
}

class ManagePollsViewModel : ViewModel() {

    private val repo = VoteRepository()

    private val _state = MutableStateFlow<ManageState>(ManageState.Loading)
    val state: StateFlow<ManageState> = _state.asStateFlow()

    private val _actionState = MutableStateFlow<PollActionState>(PollActionState.Idle)
    val actionState: StateFlow<PollActionState> = _actionState.asStateFlow()

    init { loadPolls() }

    fun loadPolls() {
        viewModelScope.launch {
            repo.getAllPolls().collect { _state.value = ManageState.Ready(it) }
        }
    }

    fun createPoll(title: String, description: String, options: List<String>) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            _actionState.value = PollActionState.Working
            val poll = Poll(
                title = title.trim(),
                description = description.trim(),
                options = options.map { it.trim() }.filter { it.isNotBlank() },
                active = true,
                createdBy = uid,
                createdAt = System.currentTimeMillis()
            )
            val result = repo.createPoll(poll)
            _actionState.value = if (result.isSuccess) PollActionState.Done
            else PollActionState.Failed(result.exceptionOrNull()?.message ?: "Failed to create poll")
        }
    }

    fun updatePoll(poll: Poll, title: String, description: String, options: List<String>) {
        viewModelScope.launch {
            _actionState.value = PollActionState.Working
            val updated = poll.copy(
                title = title.trim(),
                description = description.trim(),
                options = options.map { it.trim() }.filter { it.isNotBlank() }
            )
            val result = repo.updatePoll(updated)
            _actionState.value = if (result.isSuccess) PollActionState.Done
            else PollActionState.Failed(result.exceptionOrNull()?.message ?: "Failed to update poll")
        }
    }

    fun toggleActive(pollId: String, currentActive: Boolean) {
        viewModelScope.launch {
            repo.togglePollActive(pollId, !currentActive)
        }
    }

    fun deletePoll(pollId: String) {
        viewModelScope.launch {
            _actionState.value = PollActionState.Working
            val result = repo.deletePoll(pollId)
            _actionState.value = if (result.isSuccess) PollActionState.Done
            else PollActionState.Failed(result.exceptionOrNull()?.message ?: "Failed to delete poll")
        }
    }

    fun resetAction() { _actionState.value = PollActionState.Idle }
}
