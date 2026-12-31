package com.griefguide.app.data

import android.content.Context
import com.griefguide.app.data.repository.DefaultGriefGuideRepository
import com.griefguide.app.data.repository.GriefGuideRepository
import com.griefguide.app.domain.GetWelcomeMessageUseCase
import com.griefguide.app.notifications.NotificationHelper

/**
 * Manual dependency container for GriefGuide.
 */
interface AppContainer {
    val repository: GriefGuideRepository
    val getWelcomeMessageUseCase: GetWelcomeMessageUseCase
    val notificationHelper: NotificationHelper
}

class DefaultAppContainer(context: Context) : AppContainer {
    override val repository: GriefGuideRepository by lazy {
        DefaultGriefGuideRepository()
    }

    override val getWelcomeMessageUseCase: GetWelcomeMessageUseCase by lazy {
        GetWelcomeMessageUseCase(repository)
    }

    override val notificationHelper: NotificationHelper by lazy {
        NotificationHelper(context.applicationContext)
    }
}
