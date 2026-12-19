package com.masterfixx.shebercrm.domain.usecase

import com.masterfixx.shebercrm.domain.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.domain.model.Lead
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.domain.model.NewLead
import com.masterfixx.shebercrm.domain.repository.AuthRepository
import com.masterfixx.shebercrm.domain.repository.LeadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeLeadRepository : LeadRepository {
    val leads = MutableStateFlow<List<Lead>>(emptyList())
    val added = mutableListOf<NewLead>()
    override fun observeLeads(): Flow<List<Lead>> = leads
    override suspend fun addLead(lead: NewLead) { added += lead }
    override suspend fun updateStatus(id: String, status: LeadStatus) {
        leads.value = leads.value.map { if (it.id == id) it.copy(status = status) else it }
    }
    override suspend fun deleteLead(lead: Lead) { leads.value = leads.value - lead }
}

class FakeAnalytics : AnalyticsTracker {
    val events = mutableListOf<String>()
    override fun screen(name: String) = Unit
    override fun event(name: String, parameterName: String, parameterValue: String) { events += name }
}

class FakeAuthRepository : AuthRepository {
    val calls = mutableListOf<String>()
    override val currentUserId: String? = null
    override suspend fun signIn(email: String, password: String) { calls += "signIn:$email" }
    override suspend fun signUp(email: String, password: String) { calls += "signUp:$email" }
    override fun signOut() = Unit
}

fun lead(
    id: String,
    name: String = "Client $id",
    status: LeadStatus = LeadStatus.NEW,
    createdAt: Long = 0L,
    address: String = "ул. Абая, 1"
) = Lead(id, name, "+7 701 000 0000", address, "Офис", 4, "IP (Hikvision)", "NVR", status, createdAt)

fun newLead(
    name: String = "Алия",
    phone: String = "+7 701 111 2233",
    address: String = "мкр. Самал-2, 15",
    cameraCount: Int = 4
) = NewLead(name, phone, address, "Квартира", cameraCount, "IP (Hikvision)", "NVR")
