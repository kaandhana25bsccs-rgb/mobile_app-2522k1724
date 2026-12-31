package com.griefguide.app.data.repository

import com.griefguide.app.data.local.ThemeMode
import com.griefguide.app.data.local.UserPreferencesDataStore
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val onboardingCompleted: Flow<Boolean>
    val themeMode: Flow<ThemeMode>
    val notificationsEnabled: Flow<Boolean>
    val biometricLockEnabled: Flow<Boolean>

    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setBiometricLockEnabled(enabled: Boolean)
}

class DefaultUserPreferencesRepository(
    private val dataStore: UserPreferencesDataStore
) : UserPreferencesRepository {
    override val onboardingCompleted: Flow<Boolean> = dataStore.onboardingCompleted
    override val themeMode: Flow<ThemeMode> = dataStore.themeMode
    override val notificationsEnabled: Flow<Boolean> = dataStore.notificationsEnabled
    override val biometricLockEnabled: Flow<Boolean> = dataStore.biometricLockEnabled

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.setOnboardingCompleted(completed)
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.setThemeMode(mode)
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.setNotificationsEnabled(enabled)
    }

    override suspend fun setBiometricLockEnabled(enabled: Boolean) {
        dataStore.setBiometricLockEnabled(enabled)
    }
}
