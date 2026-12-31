package com.griefguide.app.data.repository

import com.griefguide.app.data.local.UserPreferencesDataStore
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val onboardingCompleted: Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)
}

class DefaultUserPreferencesRepository(
    private val dataStore: UserPreferencesDataStore
) : UserPreferencesRepository {
    override val onboardingCompleted: Flow<Boolean> = dataStore.onboardingCompleted

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.setOnboardingCompleted(completed)
    }
}
