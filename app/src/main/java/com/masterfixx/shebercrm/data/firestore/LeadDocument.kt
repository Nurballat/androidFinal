package com.masterfixx.shebercrm.data.firestore

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import com.masterfixx.shebercrm.domain.model.Lead
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.domain.model.NewLead

/** Firestore DTO: every field has a default for safe document deserialization. */
data class LeadDocument(
    @DocumentId val id: String = "",
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val objectType: String = "",
    val cameraCount: Int = 0,
    val cameraType: String = "",
    val recorder: String = "",
    val status: String = "NEW",
    val notes: String = "",
    val photoLocalPath: String = "",
    /** Creation time in epoch milliseconds; also the sort key of the list query. */
    val createdAtOrder: Long = 0L,
    @ServerTimestamp val serverTimestamp: Timestamp? = null
)

fun LeadDocument.toDomain() = Lead(
    id = id,
    name = name,
    phone = phone,
    address = address,
    objectType = objectType,
    cameraCount = cameraCount,
    cameraType = cameraType,
    recorder = recorder,
    // Unknown values (e.g. written by an older app version) fall back to NEW instead of crashing.
    status = LeadStatus.entries.firstOrNull { it.name == status } ?: LeadStatus.NEW,
    createdAtMillis = createdAtOrder,
    notes = notes,
    photoPath = photoLocalPath.takeIf { it.isNotBlank() }
)

fun NewLead.toDocument(photoPath: String, createdAt: Long) = LeadDocument(
    name = name,
    phone = phone,
    address = address,
    objectType = objectType,
    cameraCount = cameraCount,
    cameraType = cameraType,
    recorder = recorder,
    status = LeadStatus.NEW.name,
    notes = notes,
    photoLocalPath = photoPath,
    createdAtOrder = createdAt
)
