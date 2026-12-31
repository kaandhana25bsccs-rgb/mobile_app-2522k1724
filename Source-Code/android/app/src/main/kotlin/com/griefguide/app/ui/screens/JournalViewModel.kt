package com.griefguide.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.griefguide.app.data.local.JournalEntryEntity
import com.griefguide.app.data.local.JournalEntryType
import com.griefguide.app.data.repository.JournalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class JournalUiState(
    val selectedType: JournalEntryType = JournalEntryType.MEMORY,
    val memories: List<JournalEntryEntity> = emptyList(),
    val letters: List<JournalEntryEntity> = emptyList(),
    val isLoading: Boolean = true
) {
    val visibleEntries: List<JournalEntryEntity>
        get() = if (selectedType == JournalEntryType.MEMORY) memories else letters
}

class JournalViewModel(
    private val journalRepository: JournalRepository
) : ViewModel() {

    private val selectedTypeFlow = MutableStateFlow(JournalEntryType.MEMORY)

    val uiState: StateFlow<JournalUiState> = combine(
        selectedTypeFlow,
        journalRepository.observeAllEntries()
    ) { selectedType, entries ->
        JournalUiState(
            selectedType = selectedType,
            memories = entries.filter { it.entryType == JournalEntryType.MEMORY },
            letters = entries.filter { it.entryType == JournalEntryType.UNSENT_LETTER },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JournalUiState()
    )

    fun selectTab(type: JournalEntryType) {
        selectedTypeFlow.value = type
    }

    fun saveEntry(title: String, content: String, type: JournalEntryType) {
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()
        if (trimmedTitle.isEmpty() && trimmedContent.isEmpty()) return

        val now = System.currentTimeMillis()
        viewModelScope.launch {
            journalRepository.saveEntry(
                JournalEntryEntity(
                    title = trimmedTitle.ifEmpty {
                        if (type == JournalEntryType.MEMORY) "Untitled Memory" else "Unsent Letter"
                    },
                    content = trimmedContent,
                    createdAt = now,
                    updatedAt = now,
                    entryType = type
                )
            )
        }
    }

    fun deleteEntry(entry: JournalEntryEntity) {
        viewModelScope.launch {
            journalRepository.deleteEntry(entry)
        }
    }

    class Factory(
        private val journalRepository: JournalRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(JournalViewModel::class.java)) {
                return JournalViewModel(journalRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
