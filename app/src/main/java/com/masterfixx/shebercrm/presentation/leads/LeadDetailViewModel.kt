package com.masterfixx.shebercrm.presentation.leads

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterfixx.shebercrm.R
import com.masterfixx.shebercrm.domain.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.domain.model.Lead
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.domain.model.toAppError
import com.masterfixx.shebercrm.domain.usecase.DeleteLeadUseCase
import com.masterfixx.shebercrm.domain.usecase.ObserveLeadUseCase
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

data class LeadDetailUiState(
    val isLoading: Boolean = true,
    /** Null after loading means the lead does not exist (for example, it was deleted). */
    val lead: Lead? = null,
    @StringRes val error: Int? = null,
    @StringRes val operationError: Int? = null,
    /** Set once the lead was deleted, so the screen can close itself. */
    val isDeleted: Boolean = false
)

private data class DetailEvents(@StringRes val operationError: Int? = null, val isDeleted: Boolean = false)

/** The lead id comes from the navigation route argument through [SavedStateHandle]. */
@OptIn(ExperimentalCoroutinesApi::class)
class LeadDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val observeLead: ObserveLeadUseCase,
    private val updateLeadStatus: UpdateLeadStatusUseCase,
    private val deleteLeadUseCase: DeleteLeadUseCase,
    private val analytics: AnalyticsTracker
) : ViewModel() {
    private val leadId: String = checkNotNull(savedStateHandle[LEAD_ID_ARG]) { "Missing $LEAD_ID_ARG argument" }
    private val retrySignal = MutableStateFlow(0)
    private val events = MutableStateFlow(DetailEvents())

    private val loaded = retrySignal.flatMapLatest {
        observeLead(leadId)
            .map { LeadDetailUiState(isLoading = false, lead = it) }
            .onStart { emit(LeadDetailUiState(isLoading = true)) }
            .catch { emit(LeadDetailUiState(isLoading = false, error = it.toAppError().messageRes())) }
    }

    val uiState: StateFlow<LeadDetailUiState> = combine(loaded, events) { state, e ->
        state.copy(operationError = e.operationError, isDeleted = e.isDeleted)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LeadDetailUiState())

    fun retry() = retrySignal.update { it + 1 }

    fun onStatusChange(status: LeadStatus) = runOperation(R.string.lead_update_failed) {
        updateLeadStatus(leadId, status)
    }

    fun onDelete() {
        val lead = uiState.value.lead ?: return
        runOperation(R.string.lead_delete_failed) {
            deleteLeadUseCase(lead)
            events.update { it.copy(isDeleted = true) }
        }
    }

    fun onOperationErrorShown() = events.update { it.copy(operationError = null) }

    fun logScreen() = analytics.screen("lead_detail")

    private fun runOperation(@StringRes failureRes: Int, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                events.update { it.copy(operationError = failureRes) }
            }
        }
    }

    companion object {
        /** Name of the route argument, shared with the navigation graph. */
        const val LEAD_ID_ARG = "leadId"
    }
}
