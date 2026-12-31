package com.griefguide.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.griefguide.app.data.local.ImportantDateEntity
import com.griefguide.app.data.local.ImportantDateType
import com.griefguide.app.data.repository.ImportantDateRepository
import com.griefguide.app.notifications.NotificationHelper
import com.griefguide.app.utils.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ImportantDateUiItem(
    val entity: ImportantDateEntity,
    val daysRemaining: Long,
    val formattedDate: String
)

data class DatesUiState(
    val dates: List<ImportantDateUiItem> = emptyList(),
    val isLoading: Boolean = true,
    val statusMessage: String? = null
)

class DatesViewModel(
    private val importantDateRepository: ImportantDateRepository,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val statusMessageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DatesUiState> = combine(
        importantDateRepository.observeAllDates(),
        statusMessageFlow
    ) { entities, statusMessage ->
        val items = entities.map { entity ->
            ImportantDateUiItem(
                entity = entity,
                daysRemaining = DateTimeUtils.daysUntilNextOccurrence(
                    dateMillis = entity.dateMillis,
                    repeatAnnually = entity.repeatAnnually
                ),
                formattedDate = DateTimeUtils.formatDate(entity.dateMillis)
            )
        }.sortedWith(
            compareBy<ImportantDateUiItem> { it.daysRemaining < 0 }
                .thenBy { it.daysRemaining }
        )
        DatesUiState(
            dates = items,
            isLoading = false,
            statusMessage = statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DatesUiState()
    )

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }

    fun saveDate(
        existing: ImportantDateEntity?,
        title: String,
        description: String,
        dateMillis: Long,
        eventType: ImportantDateType,
        repeatAnnually: Boolean,
        reminderEnabled: Boolean
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            statusMessageFlow.value = "Please enter an event title."
            return
        }

        val entity = ImportantDateEntity(
            id = existing?.id ?: 0L,
            title = trimmedTitle,
            description = description.trim(),
            dateMillis = dateMillis,
            eventType = eventType,
            repeatAnnually = repeatAnnually,
            reminderEnabled = reminderEnabled
        )

        viewModelScope.launch {
            val savedId = importantDateRepository.saveDate(entity)
            val savedEntity = entity.copy(id = savedId)
            if (savedEntity.reminderEnabled) {
                val scheduled = notificationHelper.scheduleReminder(savedEntity)
                statusMessageFlow.value = if (scheduled) {
                    "Important date saved and reminder scheduled."
                } else {
                    "Important date saved. Enable notification permission to receive reminders."
                }
            } else {
                notificationHelper.cancelReminder(savedId)
                statusMessageFlow.value = "Important date saved."
            }
        }
    }

    fun deleteDate(entity: ImportantDateEntity) {
        viewModelScope.launch {
            notificationHelper.cancelReminder(entity.id)
            importantDateRepository.deleteDate(entity)
            statusMessageFlow.value = "Important date removed."
        }
    }

    class Factory(
        private val importantDateRepository: ImportantDateRepository,
        private val notificationHelper: NotificationHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DatesViewModel::class.java)) {
                return DatesViewModel(importantDateRepository, notificationHelper) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
