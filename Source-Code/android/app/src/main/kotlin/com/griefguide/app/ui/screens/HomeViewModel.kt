package com.griefguide.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.griefguide.app.domain.GetWelcomeMessageUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val title: String = "GriefGuide"
)

class HomeViewModel(
    getWelcomeMessageUseCase: GetWelcomeMessageUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = getWelcomeMessageUseCase()
        .map { message -> HomeUiState(title = message) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    class Factory(
        private val getWelcomeMessageUseCase: GetWelcomeMessageUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(getWelcomeMessageUseCase) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
