package com.masterfixx.shebercrm.presentation.leads

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterfixx.shebercrm.R
import com.masterfixx.shebercrm.domain.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.domain.model.Lead
import com.masterfixx.shebercrm.domain.model.LeadSortOrder
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.domain.model.NewLead
import com.masterfixx.shebercrm.domain.model.toAppError
import com.masterfixx.shebercrm.domain.repository.SettingsRepository
import com.masterfixx.shebercrm.domain.usecase.CreateLeadUseCase
import com.masterfixx.shebercrm.domain.usecase.DeleteLeadUseCase
import com.masterfixx.shebercrm.domain.usecase.FilterLeadsUseCase
import com.masterfixx.shebercrm.domain.usecase.LeadFilter
import com.masterfixx.shebercrm.domain.usecase.ObserveLeadsUseCase
import com.masterfixx.shebercrm.domain.usecase.UpdateLeadStatusUseCase
import com.masterfixx.shebercrm.presentation.components.messageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private sealed interface LeadStreamState {
    data object Loading : LeadStreamState
    data class Success(val items: List<Lead>) : LeadStreamState
    data class Error(@StringRes val messageRes: Int) : LeadStreamState
}

data class LeadListUiState(
    val leads: List<Lead> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: LeadStatus? = null,
    val favoriteIds: Set<String> = emptySet(),
    val showFavoritesOnly: Boolean = false,
    val sortOrder: LeadSortOrder = LeadSortOrder.NEWEST,
    /** Counts over all leads (before search/filter), for the summary line under the title. */
    val totalCount: Int = 0,
    val newCount: Int = 0,
    val inProgressCount: Int = 0,
    val isLoading: Boolean = true,
    val simulatedError: Boolean = false,
    /** One-time message for a failed add/update/delete, shown in a Snackbar. */
    @StringRes val operationError: Int? = null,
    @StringRes val error: Int? = null
) {
    val isEmpty: Boolean get() = !isLoading && error == null && leads.isEmpty()
    val hasActiveFilter: Boolean get() = searchQuery.isNotBlank() || selectedStatus != null || showFavoritesOnly
}

/** User input above the list; kept apart from loaded data so a reload never resets it. */
private data class ListControls(
    val filter: LeadFilter = LeadFilter(),
    val simulatedError: Boolean = false,
    @StringRes val operationError: Int? = null
)

/**
 * Shared by the list, detail and add destinations (scoped to the signed-in nav graph),
 * so a status change on the detail screen is visible on the list without reloading.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LeadListViewModel(
    private val observeLeads: ObserveLeadsUseCase,
    private val filterLeads: FilterLeadsUseCase,
    private val createLead: CreateLeadUseCase,
    private val updateLeadStatus: UpdateLeadStatusUseCase,
    private val deleteLeadUseCase: DeleteLeadUseCase,
    private val analytics: AnalyticsTracker,
    settingsRepository: SettingsRepository
) : ViewModel() {
    private val controls = MutableStateFlow(ListControls())
    private val retrySignal = MutableStateFlow(0)

    // catch is applied inside flatMapLatest: an error ends only the inner stream,
    // so retrySignal stays alive and Retry can start a new subscription.
    private val leadsState: StateFlow<LeadStreamState> = retrySignal
        .flatMapLatest {
            observeLeads()
                .map<List<Lead>, LeadStreamState> { LeadStreamState.Success(it) }
                .onStart { emit(LeadStreamState.Loading) }
                .catch { emit(LeadStreamState.Error(it.toAppError().messageRes())) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LeadStreamState.Loading)

    private val sortOrder = settingsRepository.settings.map { it.sortOrder }

    val uiState: StateFlow<LeadListUiState> = combine(controls, leadsState, sortOrder) { c, stream, sort ->
        val all = (stream as? LeadStreamState.Success)?.items.orEmpty()
        LeadListUiState(
            leads = filterLeads(all, c.filter, sort),
            searchQuery = c.filter.query,
            selectedStatus = c.filter.status,
            favoriteIds = c.filter.favoriteIds,
            showFavoritesOnly = c.filter.favoritesOnly,
            sortOrder = sort,
            totalCount = all.size,
            newCount = all.count { it.status == LeadStatus.NEW },
            inProgressCount = all.count { it.status == LeadStatus.IN_PROGRESS },
            isLoading = stream is LeadStreamState.Loading && !c.simulatedError,
            simulatedError = c.simulatedError,
            operationError = c.operationError,
            error = when {
                c.simulatedError -> R.string.error_simulated
                stream is LeadStreamState.Error -> stream.messageRes
                else -> null
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LeadListUiState())

    private val allLeads: List<Lead> get() = (leadsState.value as? LeadStreamState.Success)?.items.orEmpty()

    private fun updateFilter(change: (LeadFilter) -> LeadFilter) =
        controls.update { it.copy(filter = change(it.filter)) }

    fun onSearchChange(query: String) = updateFilter { it.copy(query = query) }
    fun onStatusSelected(status: LeadStatus?) = updateFilter { it.copy(status = status, favoritesOnly = false) }
    fun onFavoritesFilterClick() = updateFilter { it.copy(favoritesOnly = !it.favoritesOnly, status = null) }
    fun onFavoriteClick(id: String) = updateFilter {
        it.copy(favoriteIds = if (id in it.favoriteIds) it.favoriteIds - id else it.favoriteIds + id)
    }

    fun onSimulatedErrorChange(enabled: Boolean) {
        controls.update { it.copy(simulatedError = enabled) }
        if (!enabled) refresh()
    }

    fun refresh() = retrySignal.update { it + 1 }
    fun findLead(id: String): Lead? = allLeads.firstOrNull { it.id == id }

    /**
     * Runs in this ViewModel (not the form's) so saving continues after the form screen closes;
     * Firestore confirms the write only once it reaches the server.
     */
    fun addLead(lead: NewLead) = runOperation(R.string.lead_create_failed) { createLead(lead) }

    fun updateStatus(id: String, status: LeadStatus) =
        runOperation(R.string.lead_update_failed) { updateLeadStatus(id, status) }

    fun deleteLead(id: String) {
        val lead = findLead(id) ?: return
        runOperation(R.string.lead_delete_failed) { deleteLeadUseCase(lead) }
    }

    private fun runOperation(@StringRes failureRes: Int, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                controls.update { it.copy(operationError = failureRes) }
            }
        }
    }

    /** Called by the UI after the Snackbar with [LeadListUiState.operationError] was shown. */
    fun onOperationErrorShown() = controls.update { it.copy(operationError = null) }

    fun logScreen(name: String) = analytics.screen(name)
}
