package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.swopnoDataStore: DataStore<Preferences> by preferencesDataStore(name = "swopno_settings")

data class SwopnoUserSettings(
    val onboardingCompleted: Boolean = false,
    val darkThemeEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val customBackendUrl: String = ""
)

class SwopnoPreferences(context: Context) {
    private val dataStore = context.applicationContext.swopnoDataStore

    companion object {
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        private val KEY_DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
        private val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        private val KEY_BACKEND_URL = stringPreferencesKey("sslcommerz_backend_url")
    }

    val settingsFlow: Flow<SwopnoUserSettings> = dataStore.data.map { prefs ->
        SwopnoUserSettings(
            onboardingCompleted = prefs[KEY_ONBOARDING_DONE] ?: false,
            darkThemeEnabled = prefs[KEY_DARK_THEME] ?: true,
            notificationsEnabled = prefs[KEY_NOTIFICATIONS] ?: true,
            customBackendUrl = prefs[KEY_BACKEND_URL] ?: ""
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[KEY_ONBOARDING_DONE] = completed }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_DARK_THEME] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_NOTIFICATIONS] = enabled }
    }

    suspend fun setCustomBackendUrl(url: String) {
        dataStore.edit { it[KEY_BACKEND_URL] = url.trim() }
    }
}
