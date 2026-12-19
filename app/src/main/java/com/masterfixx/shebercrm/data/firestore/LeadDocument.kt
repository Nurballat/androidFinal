package com.masterfixx.shebercrm.data.firestore

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.Timestamp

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
    val createdAt: String = "",
    val notes: String = "",
    val photoLocalPath: String = "",
    val createdAtOrder: Long = 0L,
    @ServerTimestamp val serverTimestamp: Timestamp? = null
)
