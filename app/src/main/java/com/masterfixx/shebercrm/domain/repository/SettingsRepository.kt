package com.masterfixx.shebercrm.domain.repository

import com.masterfixx.shebercrm.domain.model.AppSettings
import com.masterfixx.shebercrm.domain.model.LeadSortOrder
import com.masterfixx.shebercrm.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setSortOrder(order: LeadSortOrder)
}
