package com.griefguide.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "griefguide_prefs")

class UserPreferencesDataStore(private val context: Context) {
    private val onboardingCompletedKey = booleanPreferencesKey("onboarding_completed")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val notificationsEnabledKey = booleanPreferencesKey("notifications_enabled")
    private val biometricLockEnabledKey = booleanPreferencesKey("biometric_lock_enabled")

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[onboardingCompletedKey] ?: false }

    val themeMode: Flow<ThemeMode> = context.dataStore.data
        .map { prefs ->
            val raw = prefs[themeModeKey] ?: ThemeMode.SYSTEM.name
            runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
        }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[notificationsEnabledKey] ?: true }

    val biometricLockEnabled: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[biometricLockEnabledKey] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs -> prefs[onboardingCompletedKey] = completed }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs -> prefs[themeModeKey] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[notificationsEnabledKey] = enabled }
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[biometricLockEnabledKey] = enabled }
    }
}
