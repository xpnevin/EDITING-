package com.editing.ai.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Persists app settings in encrypted SharedPreferences so the API key
 * never sits in plain text on disk.
 */
class SettingsStore(context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        context.applicationContext,
        PREFS_NAME,
        MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    var apiKey: String
        get() = prefs.getString(KEY_API_KEY, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_API_KEY, value).apply()
        }

    var model: String
        get() = prefs.getString(KEY_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL
        set(value) {
            prefs.edit().putString(KEY_MODEL, value).apply()
        }

    /** Demo mode lets the app answer without any API key. */
    var demoMode: Boolean
        get() = prefs.getBoolean(KEY_DEMO_MODE, true)
        set(value) {
            prefs.edit().putBoolean(KEY_DEMO_MODE, value).apply()
        }

    companion object {
        const val DEFAULT_MODEL = "gemini-2.5-flash"

        private const val PREFS_NAME = "editing_ai_secure_prefs"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_MODEL = "model"
        private const val KEY_DEMO_MODE = "demo_mode"
    }
}
