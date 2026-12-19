package com.masterfixx.shebercrm.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterfixx.shebercrm.data.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.domain.model.LeadSortOrder
import com.masterfixx.shebercrm.domain.repository.LeadDataRepository
import com.masterfixx.shebercrm.domain.repository.SettingsRepository
import com.masterfixx.shebercrm.model.Lead
import com.masterfixx.shebercrm.model.LeadStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface LeadStreamState {
    data object Loading : LeadStreamState
    data class Success(val items: List<Lead>) : LeadStreamState
    data class Error(val message: String) : LeadStreamState
}

data class LeadListUiState(
    val leads: List<Lead> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: LeadStatus? = null,
    val favoriteIds: Set<Int> = emptySet(),
    val showFavoritesOnly: Boolean = false,
    val sortOrder: LeadSortOrder = LeadSortOrder.NEWEST,
    /** Counts over all leads (before search/filter), for the summary line under the title. */
    val totalCount: Int = 0,
    val newCount: Int = 0,
    val inProgressCount: Int = 0,
    val isLoading: Boolean = true,
    val simulatedError: Boolean = false,
    val operationError: String? = null,
    val error: String? = null
) {
    val isEmpty: Boolean get() = !isLoading && error == null && leads.isEmpty()
    val hasActiveFilter: Boolean get() = searchQuery.isNotBlank() || selectedStatus != null || showFavoritesOnly
}

@OptIn(ExperimentalCoroutinesApi::class)
class LeadListViewModel(
    private val repository: LeadDataRepository,
    private val analytics: AnalyticsTracker,
    settingsRepository: SettingsRepository
) : ViewModel() {
    private val _filters = MutableStateFlow(LeadListUiState())

    private val retrySignal = MutableStateFlow(0)
    // catch is applied inside flatMapLatest: an error ends only the inner stream,
    // so the outer retrySignal stays alive and Retry can start a new subscription.
    private val leadsState: StateFlow<LeadStreamState> = retrySignal
        .flatMapLatest {
            repository.observeLeads()
                .map<List<Lead>, LeadStreamState> { items -> LeadStreamState.Success(items) }
                .onStart { emit(LeadStreamState.Loading) }
                .catch { error -> emit(LeadStreamState.Error(error.message ?: "Не удалось загрузить заявки")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LeadStreamState.Loading)

    private val sortOrder = settingsRepository.settings.map { it.sortOrder }

    val uiState: StateFlow<LeadListUiState> = combine(_filters, leadsState, sortOrder) { filter, stream, sort ->
        val all = (stream as? LeadStreamState.Success)?.items.orEmpty()
        val filtered = all.filter { lead ->
            (filter.selectedStatus == null || lead.status == filter.selectedStatus) &&
                (!filter.showFavoritesOnly || lead.id in filter.favoriteIds) &&
                (filter.searchQuery.isBlank() || lead.name.contains(filter.searchQuery, true) ||
                    lead.address.contains(filter.searchQuery, true))
        }
        filter.copy(
            leads = filtered.sortedWith(sort),
            sortOrder = sort,
            totalCount = all.size,
            newCount = all.count { it.status == LeadStatus.NEW },
            inProgressCount = all.count { it.status == LeadStatus.IN_PROGRESS },
            isLoading = stream is LeadStreamState.Loading,
            error = when {
                filter.simulatedError -> "Это тестовая ошибка. Выключите её в настройках, раздел «Для демонстрации»."
                stream is LeadStreamState.Error -> stream.message
                else -> null
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LeadListUiState())

    /** Firestore already returns newest first, so NEWEST keeps the original order. */
    private fun List<Lead>.sortedWith(order: LeadSortOrder): List<Lead> = when (order) {
        LeadSortOrder.NEWEST -> this
        LeadSortOrder.NAME -> sortedBy { it.name.lowercase() }
        LeadSortOrder.STATUS -> sortedBy { it.status.ordinal }
    }

    private var addJob: Job? = null
    private val allLeads: List<Lead> get() = (leadsState.value as? LeadStreamState.Success)?.items.orEmpty()

    fun onSearchChange(query: String) = _filters.update { it.copy(searchQuery = query) }
    fun onStatusSelected(status: LeadStatus?) = _filters.update { it.copy(selectedStatus = status, showFavoritesOnly = false) }
    fun onFavoritesFilterClick() = _filters.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly, selectedStatus = null) }
    fun onFavoriteClick(id: Int) = _filters.update { state ->
        state.copy(favoriteIds = if (id in state.favoriteIds) state.favoriteIds - id else state.favoriteIds + id)
    }

    fun onSimulatedErrorChange(enabled: Boolean) {
        _filters.update { it.copy(simulatedError = enabled) }
        if (!enabled) refresh()
    }
    fun refresh() { retrySignal.update { it + 1 } }
    fun findLead(id: Int): Lead? = allLeads.firstOrNull { it.id == id }

    fun addLead(name: String, phone: String, address: String, objectType: String,
                cameraCount: Int, cameraType: String, recorder: String, sitePhoto: Bitmap? = null) {
        val newLead = Lead(
            id = System.nanoTime().toInt(), name = name, phone = phone, address = address,
            objectType = objectType, cameraCount = cameraCount, cameraType = cameraType,
            recorder = recorder, status = LeadStatus.NEW, createdAt = "Сегодня", sitePhoto = sitePhoto
        )
        addJob?.cancel()
        addJob = viewModelScope.launch {
            try {
                repository.addLead(newLead)
                analytics.event("lead_created", "object_type", objectType)
                _filters.update { it.copy(operationError = null) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _filters.update { it.copy(operationError = e.message ?: "Не удалось создать заявку") } }
        }
    }

    fun updateStatus(id: Int, status: LeadStatus) {
        val lead = findLead(id) ?: return
        viewModelScope.launch {
            try {
                repository.updateStatus(lead, status)
                analytics.event("lead_status_changed", "new_status", status.name.lowercase())
                _filters.update { it.copy(operationError = null) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _filters.update { it.copy(operationError = e.message ?: "Не удалось изменить статус") } }
        }
    }

    fun deleteLead(id: Int) {
        val lead = findLead(id) ?: return
        viewModelScope.launch {
            try {
                repository.deleteLead(lead)
                analytics.event("lead_deleted", "lead_type", lead.objectType)
                _filters.update { it.copy(operationError = null) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _filters.update { it.copy(operationError = e.message ?: "Не удалось удалить заявку") } }
        }
    }

    /** Called by the UI after the Snackbar with [LeadListUiState.operationError] was shown. */
    fun onOperationErrorShown() = _filters.update { it.copy(operationError = null) }

    fun logScreen(name: String) = analytics.screen(name)
}
