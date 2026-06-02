package com.example.journalapp.ui.screens.wellness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.util.wellness.BreathingManager
import com.example.journalapp.util.wellness.BreathingPhase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BreathingViewModel @Inject constructor(
    private val breathingManager: BreathingManager
) : ViewModel() {

    private val _currentPhase = MutableStateFlow<BreathingPhase>(BreathingPhase.Inhale)
    val currentPhase = _currentPhase.asStateFlow()

    private val _isExercising = MutableStateFlow(false)
    val isExercising = _isExercising.asStateFlow()

    fun toggleExercise() {
        if (_isExercising.value) {
            _isExercising.value = false
            // Stopping is handled by the scope of the flow collection
        } else {
            _isExercising.value = true
            startExercise()
        }
    }

    private fun startExercise() {
        viewModelScope.launch {
            breathingManager.startBoxBreathing().collect { phase ->
                if (!_isExercising.value) return@collect
                _currentPhase.value = phase
            }
        }
    }
}
