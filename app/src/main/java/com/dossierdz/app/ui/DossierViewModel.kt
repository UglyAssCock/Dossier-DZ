package com.dossierdz.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dossierdz.app.data.AppLanguage
import com.dossierdz.app.data.Dossier
import com.dossierdz.app.data.DossierRepository
import com.dossierdz.app.data.OfficialPortal
import com.dossierdz.app.data.UserPreferencesRepository
import com.dossierdz.app.data.UserPreferencesState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DossierUiState(
    val allDossiers: List<Dossier> = emptyList(),
    val filteredDossiers: List<Dossier> = emptyList(),
    val favoriteDossiers: List<Dossier> = emptyList(),
    val officialPortals: List<OfficialPortal> = emptyList(),
    val searchQuery: String = "",
    val preferences: UserPreferencesState = UserPreferencesState(),
    val isLoaded: Boolean = false
) {
    fun findDossierById(dossierId: String): Dossier? =
        allDossiers.firstOrNull { it.id == dossierId }
}

class DossierViewModel(application: Application) : AndroidViewModel(application) {

    private val dossierRepository = DossierRepository(application.applicationContext)
    private val preferencesRepository = UserPreferencesRepository(application.applicationContext)

    private val allDossiersFlow = MutableStateFlow<List<Dossier>>(emptyList())
    private val searchQueryFlow = MutableStateFlow("")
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
        searchQueryFlow,
        preferencesRepository.preferencesFlow
    ) { dossiers, query, prefs ->
        val filtered = if (query.isBlank()) {
            dossiers
        } else {
            dossiers.filter { dossier -> DossierRepository.matchesQuery(dossier, query) }
        }
        val favorites = dossiers.filter { it.id in prefs.favoriteDossierIds }

        DossierUiState(
            allDossiers = dossiers,
            filteredDossiers = filtered,
            favoriteDossiers = favorites,
            officialPortals = officialPortals,
            searchQuery = query,
            preferences = prefs,
            isLoaded = dossiers.isNotEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DossierUiState(officialPortals = officialPortals)
    )

    fun onSearchQueryChange(newQuery: String) {
        searchQueryFlow.value = newQuery
    }

    fun clearSearch() {
        searchQueryFlow.value = ""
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

    fun toggleFavorite(dossierId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleFavorite(dossierId)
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
