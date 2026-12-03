package uk.ac.tees.mad.votecampus.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.voteDataStore: DataStore<Preferences> by preferencesDataStore(name = "vote_status")

class VoteStatusCache(private val context: Context) {

    companion object {
        private val VOTED_POLLS_KEY = stringSetPreferencesKey("voted_polls")
    }

    val votedPollIds: Flow<Set<String>> = context.voteDataStore.data.map { prefs ->
        prefs[VOTED_POLLS_KEY] ?: emptySet()
    }

    suspend fun markVoted(pollId: String) {
        context.voteDataStore.edit { prefs ->
            val current = prefs[VOTED_POLLS_KEY] ?: emptySet()
            prefs[VOTED_POLLS_KEY] = current + pollId
        }
    }

    suspend fun hasVoted(pollId: String): Boolean {
        var result = false
        context.voteDataStore.edit { prefs ->
            result = (prefs[VOTED_POLLS_KEY] ?: emptySet()).contains(pollId)
        }
        return result
    }

    suspend fun clearAll() {
        context.voteDataStore.edit { prefs ->
            prefs[VOTED_POLLS_KEY] = emptySet()
        }
    }
}
