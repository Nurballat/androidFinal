package com.masterfixx.shebercrm.domain.repository

import com.masterfixx.shebercrm.domain.model.Lead
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.domain.model.NewLead
import kotlinx.coroutines.flow.Flow

/** Leads of the signed-in user. Failures are reported as [com.masterfixx.shebercrm.domain.model.AppException]. */
interface LeadRepository {
    /** Newest first. Emits again whenever a lead is added, changed or deleted. */
    fun observeLeads(): Flow<List<Lead>>
    suspend fun addLead(lead: NewLead)
    suspend fun updateStatus(id: String, status: LeadStatus)
    /** Also removes the lead's site photo from the device. */
    suspend fun deleteLead(lead: Lead)
}
