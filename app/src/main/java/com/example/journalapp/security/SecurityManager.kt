package com.example.journalapp.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun getDatabasePassphrase(): ByteArray {
        val key = sharedPreferences.getString(DB_PASSPHRASE_KEY, null)
        return if (key == null) {
            val bytes = ByteArray(32)
            SecureRandom().nextBytes(bytes)
            val base64Key = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
            sharedPreferences.edit().putString(DB_PASSPHRASE_KEY, base64Key).apply()
            bytes
        } else {
            try {
                android.util.Base64.decode(key, android.util.Base64.NO_WRAP)
            } catch (e: Exception) {
                // Fallback for old incorrectly encoded keys
                key.toByteArray()
            }
        }
    }

    companion object {
        private const val DB_PASSPHRASE_KEY = "db_passphrase"
    }
}
