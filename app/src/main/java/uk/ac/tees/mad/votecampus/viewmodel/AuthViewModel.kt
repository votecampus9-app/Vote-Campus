package uk.ac.tees.mad.votecampus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            _state.value = try {
                auth.signInWithEmailAndPassword(email, password).await()
                AuthState.Success
            } catch (e: Exception) {
                AuthState.Error(e.message ?: "Sign in failed")
            }
        }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            _state.value = try {
                auth.createUserWithEmailAndPassword(email, password).await()
                AuthState.Success
            } catch (e: Exception) {
                AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun reset() { _state.value = AuthState.Idle }
}
