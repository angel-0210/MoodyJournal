package com.example.journalapp.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.data.local.entity.Users
import com.example.journalapp.data.preferences.PreferencesManager
import com.example.journalapp.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val email = _uiState.value.email.trim()
                val password = _uiState.value.password

                if (email.isEmpty() || password.isEmpty()) {
                    _uiState.update { it.copy(isLoading = false, error = "Email and password cannot be empty") }
                    return@launch
                }

                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    _uiState.update { it.copy(isLoading = false, error = "Invalid email format") }
                    return@launch
                }

                userRepository.loginUser(email, password)
                    .onSuccess { user ->
                        preferencesManager.setUserData(user.username, user.name, user.email)
                        _uiState.update { state -> state.copy(isLoading = false) }
                        onSuccess()
                    }
                    .onFailure { err ->
                        _uiState.update { state -> state.copy(isLoading = false, error = err.message) }
                    }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Login failed: ${e.message}") }
            }
        }
    }

    fun register(confirmPassword: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val name = _uiState.value.name.trim()
                val email = _uiState.value.email.trim()
                val password = _uiState.value.password

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    _uiState.update { it.copy(isLoading = false, error = "All fields are required") }
                    return@launch
                }

                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    _uiState.update { it.copy(isLoading = false, error = "Invalid email format") }
                    return@launch
                }

                if (password != confirmPassword) {
                    _uiState.update { it.copy(isLoading = false, error = "Passwords do not match") }
                    return@launch
                }

                if (password.length < 6) {
                    _uiState.update { it.copy(isLoading = false, error = "Password must be at least 6 characters") }
                    return@launch
                }

                userRepository.registerUser(name, email, password)
                    .onSuccess {
                        val username = email.substringBefore("@")
                        preferencesManager.setUserData(username, name, email)
                        _uiState.update { state -> state.copy(isLoading = false) }
                        onSuccess()
                    }
                    .onFailure { err ->
                        _uiState.update { state -> state.copy(isLoading = false, error = err.message) }
                    }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Registration failed: ${e.message}") }
            }
        }
    }
}

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)
