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
            val newKey = generateRandomPassphrase()
            sharedPreferences.edit().putString(DB_PASSPHRASE_KEY, newKey).apply()
            newKey.toByteArray()
        } else {
            key.toByteArray()
        }
    }

    private fun generateRandomPassphrase(): String {
        val random = SecureRandom()
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return bytes.toString(Charsets.UTF_8) // Or Hex/Base64
    }

    companion object {
        private const val DB_PASSPHRASE_KEY = "db_passphrase"
    }
}
