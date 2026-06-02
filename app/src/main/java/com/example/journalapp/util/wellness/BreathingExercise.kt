package com.example.journalapp.util.wellness

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

sealed class BreathingPhase {
    object Inhale : BreathingPhase()
    object HoldIn : BreathingPhase()
    object Exhale : BreathingPhase()
    object HoldOut : BreathingPhase()
}

@Singleton
class BreathingManager @Inject constructor() {
    fun startBoxBreathing() = flow {
        while (true) {
            emit(BreathingPhase.Inhale)
            delay(4000)
            emit(BreathingPhase.HoldIn)
            delay(4000)
            emit(BreathingPhase.Exhale)
            delay(4000)
            emit(BreathingPhase.HoldOut)
            delay(4000)
        }
    }
}
