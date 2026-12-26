package com.charan.shared.data.repository.impl

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.charan.shared.data.repository.DataStoreRepository
import kotlinx.coroutines.flow.firstOrNull

class DataStoreRepositoryImpl(
    private val context: Context
) : DataStoreRepository {

    companion object {
        private val Context.dataStore by preferencesDataStore("app_preferences")
        private val KEY_SELECTED = stringPreferencesKey("selected_languages")
        private val KEY_PROVIDERS = stringPreferencesKey("selected_providers")
    }

    override suspend fun saveSelectedLanguage(languages: List<String>) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SELECTED] = languages.joinToString(separator = ",")
        }
    }

    override suspend fun getSelectedLanguages(): List<String> {
        val preferences = context.dataStore.data.firstOrNull()
        val selectedLanguagesString = preferences?.get(KEY_SELECTED) ?: "te"
        return if (selectedLanguagesString.isNotEmpty()) {
            selectedLanguagesString.split(",")
        } else {
            emptyList()
        }
    }

    override suspend fun saveSelectedProviders(providers: List<Long>) {
        context.dataStore.edit { preferences ->
            preferences[KEY_PROVIDERS] = providers.joinToString(separator = ",")
        }
    }

    override suspend fun getSelectedProviders(): List<Long> {
        val preferences = context.dataStore.data.firstOrNull()
        val selectedProvidersString = preferences?.get(KEY_PROVIDERS) ?: "8"
        return if (selectedProvidersString.isNotEmpty()) {
            selectedProvidersString.split(",").mapNotNull { it.toLongOrNull() }
        } else {
            emptyList()
        }
    }
}
