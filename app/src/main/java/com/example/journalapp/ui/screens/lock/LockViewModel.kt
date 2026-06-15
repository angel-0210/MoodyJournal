package com.example.journalapp.ui.screens.lock

import androidx.lifecycle.ViewModel
import com.example.journalapp.security.SecurityManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class LockViewModel @Inject constructor(
    private val securityManager: SecurityManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LockUiState())
    val uiState = _uiState.asStateFlow()

    fun onPinChange(pin: String) {
        if (pin.length <= 4 && pin.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(pin = pin, isError = false)
        }
    }

    fun verifyPin(): Boolean {
        val isValid = securityManager.verifyPin(_uiState.value.pin)
        if (!isValid) {
            _uiState.value = _uiState.value.copy(isError = true)
        }
        return isValid
    }

    fun togglePinEntry() {
        _uiState.value = _uiState.value.copy(showPinEntry = !_uiState.value.showPinEntry, pin = "", isError = false)
    }
}

data class LockUiState(
    val pin: String = "",
    val isError: Boolean = false,
    val showPinEntry: Boolean = false
)
