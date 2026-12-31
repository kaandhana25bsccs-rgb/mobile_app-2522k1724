package com.griefguide.app.data

import android.content.Context
import com.griefguide.app.data.local.GriefGuideDatabase
import com.griefguide.app.data.local.UserPreferencesDataStore
import com.griefguide.app.data.repository.DefaultGriefGuideRepository
import com.griefguide.app.data.repository.DefaultUserPreferencesRepository
import com.griefguide.app.data.repository.GriefGuideRepository
import com.griefguide.app.data.repository.ImportantDateRepository
import com.griefguide.app.data.repository.JournalRepository
import com.griefguide.app.data.repository.LocalImportantDateRepository
import com.griefguide.app.data.repository.LocalJournalRepository
import com.griefguide.app.data.repository.LocalSupportRepository
import com.griefguide.app.data.repository.SupportRepository
import com.griefguide.app.data.repository.UserPreferencesRepository
import com.griefguide.app.domain.GetWelcomeMessageUseCase
import com.griefguide.app.notifications.NotificationHelper

/**
 * Manual dependency container for GriefGuide.
 */
interface AppContainer {
    val repository: GriefGuideRepository
    val journalRepository: JournalRepository
    val importantDateRepository: ImportantDateRepository
    val supportRepository: SupportRepository
    val userPreferencesRepository: UserPreferencesRepository
    val getWelcomeMessageUseCase: GetWelcomeMessageUseCase
    val notificationHelper: NotificationHelper
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext
    private val database: GriefGuideDatabase by lazy {
        GriefGuideDatabase.getInstance(appContext)
    }

    override val repository: GriefGuideRepository by lazy {
        DefaultGriefGuideRepository()
    }

    override val journalRepository: JournalRepository by lazy {
        LocalJournalRepository(database.journalDao())
    }

    override val importantDateRepository: ImportantDateRepository by lazy {
        LocalImportantDateRepository(database.importantDateDao())
    }

    override val supportRepository: SupportRepository by lazy {
        LocalSupportRepository()
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        DefaultUserPreferencesRepository(UserPreferencesDataStore(appContext))
    }

    override val getWelcomeMessageUseCase: GetWelcomeMessageUseCase by lazy {
        GetWelcomeMessageUseCase(repository)
    }

    override val notificationHelper: NotificationHelper by lazy {
        NotificationHelper(appContext)
    }
}
