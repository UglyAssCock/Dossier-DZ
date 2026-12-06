package com.dossierdz.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dossier_dz_preferences"
)

data class UserPreferencesState(
    val language: AppLanguage = AppLanguage.AR,
    val isDarkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val favoriteDossierIds: Set<String> = emptySet(),
    val favoriteWilayaCodes: Set<String> = emptySet(),
    val checkedDocumentKeys: Set<String> = emptySet()
) {
    fun isFavorite(dossierId: String): Boolean = dossierId in favoriteDossierIds

    fun isWilayaFavorite(code: String): Boolean = code in favoriteWilayaCodes

    fun isDocumentChecked(dossierId: String, docId: String): Boolean =
        checklistKey(dossierId, docId) in checkedDocumentKeys

    fun checkedCountForDossier(dossier: Dossier): Int =
        dossier.requiredDocuments.count { doc -> isDocumentChecked(dossier.id, doc.id) }

    companion object {
        fun checklistKey(dossierId: String, docId: String): String = "$dossierId::$docId"
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val DARK_MODE = booleanPreferencesKey("dark_mode_v2")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val FAVORITES = stringSetPreferencesKey("favorite_dossier_ids")
        val FAVORITE_WILAYAS = stringSetPreferencesKey("favorite_wilaya_codes")
        val CHECKED_DOCUMENTS = stringSetPreferencesKey("checked_document_keys")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferencesState(
                language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.AR.code),
                isDarkMode = prefs[Keys.DARK_MODE] ?: false,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
                favoriteDossierIds = prefs[Keys.FAVORITES] ?: emptySet(),
                favoriteWilayaCodes = prefs[Keys.FAVORITE_WILAYAS] ?: emptySet(),
                checkedDocumentKeys = prefs[Keys.CHECKED_DOCUMENTS] ?: emptySet()
            )
        }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS] = enabled
        }
    }

    suspend fun toggleFavorite(dossierId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES] ?: emptySet()
            prefs[Keys.FAVORITES] = if (dossierId in current) {
                current - dossierId
            } else {
                current + dossierId
            }
        }
    }

    suspend fun toggleWilayaFavorite(code: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_WILAYAS] ?: emptySet()
            prefs[Keys.FAVORITE_WILAYAS] = if (code in current) {
                current - code
            } else {
                current + code
            }
        }
    }

    suspend fun toggleDocumentChecked(dossierId: String, docId: String) {
        val key = UserPreferencesState.checklistKey(dossierId, docId)
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CHECKED_DOCUMENTS] ?: emptySet()
            prefs[Keys.CHECKED_DOCUMENTS] = if (key in current) {
                current - key
            } else {
                current + key
            }
        }
    }

    suspend fun resetChecklistForDossier(dossierId: String) {
        val prefix = "$dossierId::"
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CHECKED_DOCUMENTS] ?: emptySet()
            prefs[Keys.CHECKED_DOCUMENTS] = current.filterNot { it.startsWith(prefix) }.toSet()
        }
    }
}
