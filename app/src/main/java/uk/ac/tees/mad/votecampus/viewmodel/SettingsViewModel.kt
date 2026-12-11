package uk.ac.tees.mad.votecampus.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uk.ac.tees.mad.votecampus.data.local.VoteStatusCache

class SettingsViewModel : ViewModel() {

    private val _biometricEnabled = MutableStateFlow(true)
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    fun load(context: Context) {
        viewModelScope.launch {
            VoteStatusCache(context).biometricEnabled.collect {
                _biometricEnabled.value = it
            }
        }
    }

    fun setBiometric(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            VoteStatusCache(context).setBiometricEnabled(enabled)
            _biometricEnabled.value = enabled
        }
    }

    fun clearCache(context: Context, onDone: () -> Unit) {
        viewModelScope.launch {
            VoteStatusCache(context).clearAll()
            onDone()
        }
    }
}