package com.griefguide.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.griefguide.app.data.model.SupportResource
import com.griefguide.app.data.model.SupportResourceType
import com.griefguide.app.data.repository.SupportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SupportUiState(
    val nameQuery: String = "",
    val cityQuery: String = "",
    val selectedLanguage: String? = null,
    val selectedType: SupportResourceType? = null,
    val availableLanguages: List<String> = emptyList(),
    val resources: List<SupportResource> = emptyList(),
    val selectedResource: SupportResource? = null
)

class SupportViewModel(
    supportRepository: SupportRepository
) : ViewModel() {

    private val nameQueryFlow = MutableStateFlow("")
    private val cityQueryFlow = MutableStateFlow("")
    private val selectedLanguageFlow = MutableStateFlow<String?>(null)
    private val selectedTypeFlow = MutableStateFlow<SupportResourceType?>(null)
    private val selectedResourceFlow = MutableStateFlow<SupportResource?>(null)

    private data class FilterState(
        val name: String,
        val city: String,
        val language: String?,
        val type: SupportResourceType?,
        val selected: SupportResource?
    )

    private val filterFlow = combine(
        nameQueryFlow,
        cityQueryFlow,
        selectedLanguageFlow,
        selectedTypeFlow,
        selectedResourceFlow
    ) { name, city, language, type, selected ->
        FilterState(name, city, language, type, selected)
    }

    val uiState: StateFlow<SupportUiState> = combine(
        supportRepository.observeResources(),
        filterFlow
    ) { allResources, filter ->
        val languages = allResources.flatMap { it.languages }.distinct().sorted()
        val filtered = allResources.filter { resource ->
            val matchesName = filter.name.isBlank() ||
                resource.name.contains(filter.name.trim(), ignoreCase = true)
            val matchesCity = filter.city.isBlank() ||
                resource.city.contains(filter.city.trim(), ignoreCase = true)
            val matchesLanguage = filter.language == null ||
                resource.languages.any { it.equals(filter.language, ignoreCase = true) }
            val matchesType = filter.type == null || resource.resourceType == filter.type
            matchesName && matchesCity && matchesLanguage && matchesType
        }
        SupportUiState(
            nameQuery = filter.name,
            cityQuery = filter.city,
            selectedLanguage = filter.language,
            selectedType = filter.type,
            availableLanguages = languages,
            resources = filtered,
            selectedResource = filter.selected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SupportUiState()
    )

    fun updateNameQuery(query: String) {
        nameQueryFlow.value = query
    }

    fun updateCityQuery(query: String) {
        cityQueryFlow.value = query
    }

    fun selectLanguage(language: String?) {
        selectedLanguageFlow.value = if (selectedLanguageFlow.value == language) null else language
    }

    fun selectType(type: SupportResourceType?) {
        selectedTypeFlow.value = if (selectedTypeFlow.value == type) null else type
    }

    fun clearFilters() {
        nameQueryFlow.value = ""
        cityQueryFlow.value = ""
        selectedLanguageFlow.value = null
        selectedTypeFlow.value = null
    }

    fun openDetails(resource: SupportResource) {
        selectedResourceFlow.value = resource
    }

    fun closeDetails() {
        selectedResourceFlow.value = null
    }

    class Factory(
        private val supportRepository: SupportRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SupportViewModel::class.java)) {
                return SupportViewModel(supportRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
