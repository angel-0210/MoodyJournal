package com.example.journalapp.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val biometricKey = booleanPreferencesKey("biometric_enabled")
    private val reminderTimeKey = stringPreferencesKey("reminder_time")
    private val usernameKey = stringPreferencesKey("username")
    private val nameKey = stringPreferencesKey("name")
    private val emailKey = stringPreferencesKey("email")

    val isBiometricEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[biometricKey] ?: false
        }

    val reminderTime: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[reminderTimeKey] ?: "20:00"
        }

    val username: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[usernameKey]
        }

    val name: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[nameKey]
        }

    val email: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[emailKey]
        }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[biometricKey] = enabled
        }
    }

    suspend fun setReminderTime(time: String) {
        context.dataStore.edit { preferences ->
            preferences[reminderTimeKey] = time
        }
    }

    suspend fun setUserData(username: String, name: String, email: String) {
        context.dataStore.edit { preferences ->
            preferences[usernameKey] = username
            preferences[nameKey] = name
            preferences[emailKey] = email
        }
    }

    suspend fun clearUserData() {
        context.dataStore.edit { preferences ->
            preferences.remove(usernameKey)
            preferences.remove(nameKey)
            preferences.remove(emailKey)
        }
    }
}
