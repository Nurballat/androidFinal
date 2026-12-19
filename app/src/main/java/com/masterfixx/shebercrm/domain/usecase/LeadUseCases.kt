package com.masterfixx.shebercrm.domain.usecase

import com.masterfixx.shebercrm.domain.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.domain.model.Lead
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.domain.model.NewLead
import com.masterfixx.shebercrm.domain.repository.LeadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class ObserveLeadsUseCase(private val repository: LeadRepository) {
    operator fun invoke(): Flow<List<Lead>> = repository.observeLeads()
}

/** One lead by id; emits null when it does not exist or was deleted. */
class ObserveLeadUseCase(private val repository: LeadRepository) {
    operator fun invoke(id: String): Flow<Lead?> =
        repository.observeLeads().map { leads -> leads.firstOrNull { it.id == id } }.distinctUntilChanged()
}

/** Validates, trims and saves a new lead, then records the analytics event. */
class CreateLeadUseCase(
    private val repository: LeadRepository,
    private val validate: ValidateLeadUseCase,
    private val analytics: AnalyticsTracker
) {
    /** @throws IllegalArgumentException when [lead] does not pass [ValidateLeadUseCase]. */
    suspend operator fun invoke(lead: NewLead) {
        require(validate(lead).isValid) { "Lead is not valid" }
        repository.addLead(
            lead.copy(name = lead.name.trim(), phone = lead.phone.trim(), address = lead.address.trim(), notes = lead.notes.trim())
        )
        analytics.event("lead_created", "object_type", lead.objectType)
    }
}

class UpdateLeadStatusUseCase(
    private val repository: LeadRepository,
    private val analytics: AnalyticsTracker
) {
    suspend operator fun invoke(id: String, status: LeadStatus) {
        repository.updateStatus(id, status)
        analytics.event("lead_status_changed", "new_status", status.name.lowercase())
    }
}

class DeleteLeadUseCase(
    private val repository: LeadRepository,
    private val analytics: AnalyticsTracker
) {
    suspend operator fun invoke(lead: Lead) {
        repository.deleteLead(lead)
        analytics.event("lead_deleted", "lead_type", lead.objectType)
    }
}
