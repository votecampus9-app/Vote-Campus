package uk.ac.tees.mad.votecampus.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uk.ac.tees.mad.votecampus.data.local.VoteStatusCache
import uk.ac.tees.mad.votecampus.data.model.Poll
import uk.ac.tees.mad.votecampus.data.model.Vote
import uk.ac.tees.mad.votecampus.data.repository.VoteRepository

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val polls: List<Poll>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

sealed class VoteSubmitState {
    object Idle : VoteSubmitState()
    object Loading : VoteSubmitState()
    data class Success(val pollId: String) : VoteSubmitState()
    data class Error(val message: String) : VoteSubmitState()
    object AlreadyVoted : VoteSubmitState()
}

class HomeViewModel : ViewModel() {

    private val repository = VoteRepository()

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _voteSubmitState = MutableStateFlow<VoteSubmitState>(VoteSubmitState.Idle)
    val voteSubmitState: StateFlow<VoteSubmitState> = _voteSubmitState.asStateFlow()

    private val _votedPollIds = MutableStateFlow<Set<String>>(emptySet())
    val votedPollIds: StateFlow<Set<String>> = _votedPollIds.asStateFlow()

    fun loadPolls() {
        viewModelScope.launch {
            repository.getActivePolls().collect { polls ->
                _uiState.value = HomeUiState.Success(polls)
            }
        }
    }

    fun loadVotedPolls(context: Context) {
        viewModelScope.launch {
            VoteStatusCache(context).votedPollIds.collect { ids ->
                _votedPollIds.value = ids
            }
        }
    }

    fun submitVote(context: Context, pollId: String, selectedOption: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            _voteSubmitState.value = VoteSubmitState.Loading
            val cache = VoteStatusCache(context)
            val alreadyVotedLocally = cache.hasVoted(pollId)
            if (alreadyVotedLocally) {
                _voteSubmitState.value = VoteSubmitState.AlreadyVoted
                return@launch
            }
            val alreadyVotedRemote = repository.hasUserVoted(userId, pollId)
            if (alreadyVotedRemote) {
                cache.markVoted(pollId)
                _voteSubmitState.value = VoteSubmitState.AlreadyVoted
                return@launch
            }
            val vote = Vote(
                userId = userId,
                pollId = pollId,
                selectedOption = selectedOption,
                timestamp = System.currentTimeMillis()
            )
            val result = repository.submitVote(vote)
            if (result.isSuccess) {
                cache.markVoted(pollId)
                _voteSubmitState.value = VoteSubmitState.Success(pollId)
            } else {
                _voteSubmitState.value = VoteSubmitState.Error(result.exceptionOrNull()?.message ?: "Vote failed")
            }
        }
    }

    fun resetVoteState() {
        _voteSubmitState.value = VoteSubmitState.Idle
    }
}
