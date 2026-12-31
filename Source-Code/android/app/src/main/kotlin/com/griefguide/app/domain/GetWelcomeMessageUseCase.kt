package com.griefguide.app.domain

import com.griefguide.app.data.repository.GriefGuideRepository
import kotlinx.coroutines.flow.Flow

/**
 * Base use-case / domain layer entry point.
 */
class GetWelcomeMessageUseCase(
    private val repository: GriefGuideRepository
) {
    operator fun invoke(): Flow<String> = repository.observeWelcomeMessage()
}
