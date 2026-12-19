package com.masterfixx.shebercrm.domain.repository

import com.masterfixx.shebercrm.model.Lead
import com.masterfixx.shebercrm.model.LeadStatus
import kotlinx.coroutines.flow.Flow

interface LeadDataRepository {
    fun observeLeads(): Flow<List<Lead>>
    suspend fun addLead(lead: Lead)
    suspend fun updateStatus(lead: Lead, status: LeadStatus)
    suspend fun deleteLead(lead: Lead)
}
