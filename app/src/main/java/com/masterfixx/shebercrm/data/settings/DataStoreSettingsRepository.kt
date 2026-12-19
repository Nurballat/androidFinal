package com.masterfixx.shebercrm.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.masterfixx.shebercrm.domain.model.AppSettings
import com.masterfixx.shebercrm.domain.model.LeadSortOrder
import com.masterfixx.shebercrm.domain.model.ThemeMode
import com.masterfixx.shebercrm.domain.repository.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/** One DataStore instance per process, as the DataStore docs require. */
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class DataStoreSettingsRepository(context: Context) : SettingsRepository {
    private val dataStore = context.settingsDataStore

    override val settings: Flow<AppSettings> = dataStore.data
        // A corrupted or unreadable file falls back to defaults instead of crashing the app.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            AppSettings(
                themeMode = prefs[THEME_MODE].toEnumOrDefault(ThemeMode.SYSTEM),
                sortOrder = prefs[SORT_ORDER].toEnumOrDefault(LeadSortOrder.NEWEST)
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    override suspend fun setSortOrder(order: LeadSortOrder) {
        dataStore.edit { it[SORT_ORDER] = order.name }
    }

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SORT_ORDER = stringPreferencesKey("lead_sort_order")
    }
}

private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T =
    this?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: default
