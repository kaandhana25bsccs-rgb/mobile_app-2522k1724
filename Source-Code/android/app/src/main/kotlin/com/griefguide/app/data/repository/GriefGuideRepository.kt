package com.griefguide.app.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Repository contract for GriefGuide data operations.
 */
interface GriefGuideRepository {
    fun observeWelcomeMessage(): Flow<String>
}

class DefaultGriefGuideRepository : GriefGuideRepository {
    override fun observeWelcomeMessage(): Flow<String> = flowOf("GriefGuide")
}
