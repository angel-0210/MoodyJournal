package com.example.journalapp.wellness

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow

sealed class BreathingPhase {
    object Inhale : BreathingPhase()
    object Hold : BreathingPhase()
    object Exhale : BreathingPhase()
}

class BreathingManager {
    fun startBoxBreathing() = flow {
        while (true) {
            emit(BreathingPhase.Inhale)
            delay(4000)
            emit(BreathingPhase.Hold)
            delay(4000)
            emit(BreathingPhase.Exhale)
            delay(4000)
            emit(BreathingPhase.Hold)
            delay(4000)
        }
    }
}
