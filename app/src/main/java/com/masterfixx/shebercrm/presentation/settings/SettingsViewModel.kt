package com.masterfixx.shebercrm.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterfixx.shebercrm.domain.model.AppSettings
import com.masterfixx.shebercrm.domain.model.LeadSortOrder
import com.masterfixx.shebercrm.domain.model.ThemeMode
import com.masterfixx.shebercrm.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {
    val uiState: StateFlow<AppSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun onThemeModeSelected(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun onSortOrderSelected(order: LeadSortOrder) {
        viewModelScope.launch { repository.setSortOrder(order) }
    }
}
