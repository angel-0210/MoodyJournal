package com.example.journalapp.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.data.preferences.PreferencesManager
import com.example.journalapp.domain.repository.JournalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.work.*
import com.example.journalapp.util.worker.ReminderWorker
import java.util.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import com.example.journalapp.security.SecurityManager
import java.io.File

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val repository: JournalRepository,
    private val securityManager: SecurityManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val isBiometricEnabled: StateFlow<Boolean> = preferencesManager.isBiometricEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    
    val hasPin: StateFlow<Boolean> = MutableStateFlow(securityManager.hasPin())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), securityManager.hasPin())

    fun updatePin(pin: String) {
        securityManager.savePin(pin)
    }

    val reminderTime: StateFlow<String> = preferencesManager.reminderTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "20:00")

    val userName: StateFlow<String> = preferencesManager.name
        .map { it ?: "User" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "User")

    val userEmail: StateFlow<String> = preferencesManager.email
        .map { it ?: "user@example.com" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "user@example.com")

    private val _logoutEvent = MutableStateFlow(false)
    val logoutEvent: StateFlow<Boolean> = _logoutEvent

    fun toggleBiometric(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setBiometricEnabled(enabled)
        }
    }

    fun updateReminderTime(time: String) {
        viewModelScope.launch {
            preferencesManager.setReminderTime(time)
            scheduleNotification(time)
        }
    }

    private fun scheduleNotification(time: String) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelAllWorkByTag("daily_reminder")

        val parts = time.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val delay = calendar.timeInMillis - System.currentTimeMillis()

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .addTag("daily_reminder")
            .build()

        workManager.enqueueUniquePeriodicWork(
            "daily_reminder",
            ExistingPeriodicWorkPolicy.REPLACE,
            request
        )
    }

    fun exportToCSV(onResult: (File?) -> Unit) {
        viewModelScope.launch {
            try {
                val entries = repository.getAllEntries().first()
                if (entries.isEmpty()) {
                    onResult(null)
                    return@launch
                }

                val file = File(context.cacheDir, "journal_export.csv")
                file.bufferedWriter().use { out ->
                    out.write("Date,Title,Mood,Intensity,Content\n")
                    entries.forEach {
                        val title = it.title.replace("\"", "\"\"")
                        val content = it.content.replace("\"", "\"\"")
                        out.write("${it.date},\"$title\",\"${it.mood}\",${it.moodIntensity},\"$content\"\n")
                    }
                }
                onResult(file)
            } catch (e: Exception) {
                onResult(null)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                preferencesManager.clearUserData()
                WorkManager.getInstance(context).cancelAllWorkByTag("daily_reminder")
                _logoutEvent.update { true }
            } catch (e: Exception) {
                _logoutEvent.update { true }
            }
        }
    }

    fun resetLogoutEvent() {
        _logoutEvent.update { false }
    }
}
