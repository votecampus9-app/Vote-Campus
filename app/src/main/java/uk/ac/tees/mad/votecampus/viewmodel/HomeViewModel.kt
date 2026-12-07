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

sealed class PollsState {
    object Loading : PollsState()
    data class Ready(val polls: List<Poll>) : PollsState()
    data class Error(val message: String) : PollsState()
}

sealed class CastState {
    object Idle : CastState()
    object Casting : CastState()
    data class Done(val pollId: String) : CastState()
    object Duplicate : CastState()
    data class Failed(val message: String) : CastState()
}

class HomeViewModel : ViewModel() {

    private val repo = VoteRepository()

    private val _polls = MutableStateFlow<PollsState>(PollsState.Loading)
    val polls: StateFlow<PollsState> = _polls.asStateFlow()

    private val _castState = MutableStateFlow<CastState>(CastState.Idle)
    val castState: StateFlow<CastState> = _castState.asStateFlow()

    private val _votedIds = MutableStateFlow<Set<String>>(emptySet())
    val votedIds: StateFlow<Set<String>> = _votedIds.asStateFlow()

    fun load(context: Context) {
        viewModelScope.launch {
            repo.getActivePolls().collect { _polls.value = PollsState.Ready(it) }
        }
        viewModelScope.launch {
            VoteStatusCache(context).votedPollIds.collect { _votedIds.value = it }
        }
    }

    fun castVote(context: Context, pollId: String, option: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            _castState.value = CastState.Casting
            val cache = VoteStatusCache(context)
            if (cache.hasVoted(pollId) || repo.hasUserVoted(uid, pollId)) {
                cache.markVoted(pollId)
                _castState.value = CastState.Duplicate
                return@launch
            }
            val result = repo.submitVote(
                Vote(uid, pollId, option, System.currentTimeMillis())
            )
            if (result.isSuccess) {
                cache.markVoted(pollId)
                _castState.value = CastState.Done(pollId)
            } else {
                _castState.value = CastState.Failed(result.exceptionOrNull()?.message ?: "Vote failed")
            }
        }
    }

    fun resetCast() { _castState.value = CastState.Idle }
}
