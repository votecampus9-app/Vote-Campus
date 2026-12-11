package uk.ac.tees.mad.votecampus.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.voteDataStore: DataStore<Preferences> by preferencesDataStore(name = "vc_prefs")

class VoteStatusCache(private val context: Context) {

    companion object {
        private val KEY_VOTED = stringSetPreferencesKey("voted_polls")
        private val KEY_BIOMETRIC = booleanPreferencesKey("biometric_enabled")
    }

    val votedPollIds: Flow<Set<String>> = context.voteDataStore.data
        .map { it[KEY_VOTED] ?: emptySet() }

    val biometricEnabled: Flow<Boolean> = context.voteDataStore.data
        .map { it[KEY_BIOMETRIC] ?: true }

    suspend fun markVoted(pollId: String) {
        context.voteDataStore.edit { prefs ->
            prefs[KEY_VOTED] = (prefs[KEY_VOTED] ?: emptySet()) + pollId
        }
    }

    suspend fun hasVoted(pollId: String): Boolean =
        (context.voteDataStore.data.first()[KEY_VOTED] ?: emptySet()).contains(pollId)

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.voteDataStore.edit { it[KEY_BIOMETRIC] = enabled }
    }

    suspend fun isBiometricEnabled(): Boolean =
        context.voteDataStore.data.first()[KEY_BIOMETRIC] ?: true

    suspend fun clearAll() {
        context.voteDataStore.edit { it[KEY_VOTED] = emptySet() }
    }
}