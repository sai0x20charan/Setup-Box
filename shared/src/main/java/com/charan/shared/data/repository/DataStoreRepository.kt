package com.charan.shared.data.repository

interface DataStoreRepository {
    suspend fun saveSelectedLanguage(languages: List<String>)
    suspend fun getSelectedLanguages(): List<String>
    suspend fun saveSelectedProviders(providers: List<Long>)
    suspend fun getSelectedProviders(): List<Long>
}
