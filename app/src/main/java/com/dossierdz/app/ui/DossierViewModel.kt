package com.dossierdz.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dossierdz.app.data.AlgerianDirectoryData
import com.dossierdz.app.data.AppLanguage
import com.dossierdz.app.data.CategoryTile
import com.dossierdz.app.data.Dossier
import com.dossierdz.app.data.DossierRepository
import com.dossierdz.app.data.OfficialPortal
import com.dossierdz.app.data.UserPreferencesRepository
import com.dossierdz.app.data.UserPreferencesState
import com.dossierdz.app.data.Wilaya
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DossierUiState(
    val allDossiers: List<Dossier> = emptyList(),
    val featuredHomeDossiers: List<Dossier> = emptyList(),
    val filteredDossiers: List<Dossier> = emptyList(),
    val favoriteDossiers: List<Dossier> = emptyList(),
    val favoriteWilayas: List<Wilaya> = emptyList(),
    val categories: List<CategoryTile> = AlgerianDirectoryData.categories,
    val categoryCounts: Map<String, Int> = emptyMap(),
    val wilayas: List<Wilaya> = AlgerianDirectoryData.wilayas,
    val officialPortals: List<OfficialPortal> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val sortByLowestFees: Boolean = false,
    val preferences: UserPreferencesState = UserPreferencesState(),
    val isLoaded: Boolean = false
) {
    fun findDossierById(dossierId: String): Dossier? =
        allDossiers.firstOrNull { it.id == dossierId }
}

private data class SearchFilterState(
    val query: String = "",
    val categoryId: String? = null,
    val sortByFees: Boolean = false
)

class DossierViewModel(application: Application) : AndroidViewModel(application) {

    private val dossierRepository = DossierRepository(application.applicationContext)
    private val preferencesRepository = UserPreferencesRepository(application.applicationContext)

    private val allDossiersFlow = MutableStateFlow<List<Dossier>>(emptyList())
    private val filterFlow = MutableStateFlow(SearchFilterState())
    private val officialPortals = dossierRepository.getOfficialPortals()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = runCatching { dossierRepository.loadDossiersFromAssets() }
                .getOrDefault(emptyList())
            allDossiersFlow.value = loaded
        }
    }

    val uiState: StateFlow<DossierUiState> = combine(
        allDossiersFlow,
        filterFlow,
        preferencesRepository.preferencesFlow
    ) { dossiers, filter, prefs ->
        val counts = dossiers.groupingBy { it.categoryId }.eachCount()

        val byCategory = if (filter.categoryId.isNullOrBlank()) {
            dossiers
        } else {
            dossiers.filter { it.categoryId == filter.categoryId }
        }

        val byQuery = if (filter.query.isBlank()) {
            byCategory
        } else {
            byCategory.filter { dossier -> DossierRepository.matchesQuery(dossier, filter.query) }
        }

        val sorted = if (filter.sortByFees) {
            byQuery.sortedBy { it.estimatedFeesDzd }
        } else {
            byQuery
        }

        val dossierById = dossiers.associateBy { it.id }
        val featured = AlgerianDirectoryData.featuredHomeDossierIds
            .mapNotNull { dossierById[it] }
            .ifEmpty { dossiers.take(12) }

        val favorites = dossiers.filter { it.id in prefs.favoriteDossierIds }
        val favWilayas = AlgerianDirectoryData.wilayas.filter { it.code in prefs.favoriteWilayaCodes }

        DossierUiState(
            allDossiers = dossiers,
            featuredHomeDossiers = featured,
            filteredDossiers = sorted,
            favoriteDossiers = favorites,
            favoriteWilayas = favWilayas,
            categoryCounts = counts,
            officialPortals = officialPortals,
            searchQuery = filter.query,
            selectedCategoryId = filter.categoryId,
            sortByLowestFees = filter.sortByFees,
            preferences = prefs,
            isLoaded = dossiers.isNotEmpty()
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DossierUiState(officialPortals = officialPortals)
        )

    fun onSearchQueryChange(newQuery: String) {
        filterFlow.value = filterFlow.value.copy(query = newQuery)
    }

    fun clearSearch() {
        filterFlow.value = filterFlow.value.copy(query = "")
    }

    fun selectCategoryFilter(categoryId: String?) {
        filterFlow.value = filterFlow.value.copy(categoryId = categoryId)
    }

    fun toggleSortOrder() {
        filterFlow.value = filterFlow.value.copy(sortByFees = !filterFlow.value.sortByFees)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkMode(enabled)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun toggleFavorite(dossierId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleFavorite(dossierId)
        }
    }

    fun toggleWilayaFavorite(code: String) {
        viewModelScope.launch {
            preferencesRepository.toggleWilayaFavorite(code)
        }
    }

    fun toggleDocumentChecked(dossierId: String, docId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleDocumentChecked(dossierId, docId)
        }
    }

    fun resetChecklist(dossierId: String) {
        viewModelScope.launch {
            preferencesRepository.resetChecklistForDossier(dossierId)
        }
    }
}
