package com.onemediat.test.data.content

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.onemediat.test.domain.repository.ContentGateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContentGateRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ContentGateRepository {

    private val contentAvailableKey = booleanPreferencesKey("content_available")

    override val isContentAvailable: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[contentAvailableKey] ?: true
    }

    override suspend fun setContentAvailable(available: Boolean) {
        dataStore.edit { prefs -> prefs[contentAvailableKey] = available }
    }
}
