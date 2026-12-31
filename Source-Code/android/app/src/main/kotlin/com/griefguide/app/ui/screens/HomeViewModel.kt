package com.griefguide.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.griefguide.app.data.local.JournalEntryType
import com.griefguide.app.data.repository.JournalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val greeting: String = "Take today one moment at a time.",
    val dailyMessage: String = "There is no timeline for grief. Be gentle with yourself today.",
    val memoryCount: Int = 0,
    val letterCount: Int = 0
)

class HomeViewModel(
    journalRepository: JournalRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = journalRepository.observeAllEntries()
        .map { entries ->
            HomeUiState(
                memoryCount = entries.count { it.entryType == JournalEntryType.MEMORY },
                letterCount = entries.count { it.entryType == JournalEntryType.UNSENT_LETTER }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    class Factory(
        private val journalRepository: JournalRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(journalRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
