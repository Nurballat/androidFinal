package com.masterfixx.shebercrm.data.firestore

import android.content.Context
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.masterfixx.shebercrm.domain.repository.LeadDataRepository
import com.masterfixx.shebercrm.model.Lead
import com.masterfixx.shebercrm.model.LeadStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.snapshots
import com.google.firebase.firestore.toObjects

class FirestoreLeadRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : LeadDataRepository {
    private fun leadsCollection() = firestore.collection("users")
        .document(checkNotNull(auth.currentUser) { "Пользователь не авторизован" }.uid)
        .collection("leads")

    override fun observeLeads(): Flow<List<Lead>> =
        leadsCollection().orderBy("createdAtOrder", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot -> snapshot.toObjects<LeadDocument>().map { it.toLead() } }
            // toLead() decodes photo files from disk, so mapping must not run on the main thread.
            .flowOn(ioDispatcher)

    override suspend fun addLead(lead: Lead) {
        val localPhotoPath = withContext(ioDispatcher) {
            lead.sitePhoto?.let { bitmap ->
                val directory = File(context.filesDir, "lead_photos").apply { mkdirs() }
                val photoFile = File(directory, "lead_${System.currentTimeMillis()}.jpg")
                FileOutputStream(photoFile).use { output -> bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, output) }
                photoFile.absolutePath
            }.orEmpty()
        }
        val document = LeadDocument(
            name = lead.name, phone = lead.phone, address = lead.address,
            objectType = lead.objectType, cameraCount = lead.cameraCount,
            cameraType = lead.cameraType, recorder = lead.recorder,
            status = lead.status.name, createdAt = lead.createdAt,
            notes = lead.notes, photoLocalPath = localPhotoPath, createdAtOrder = System.currentTimeMillis()
        )
        leadsCollection().add(document).await()
    }

    override suspend fun updateStatus(lead: Lead, status: LeadStatus) {
        check(lead.firestoreId.isNotBlank()) { "У заявки отсутствует Firestore ID" }
        leadsCollection().document(lead.firestoreId).update("status", status.name).await()
    }

    override suspend fun deleteLead(lead: Lead) {
        check(lead.firestoreId.isNotBlank()) { "У заявки отсутствует Firestore ID" }
        leadsCollection().document(lead.firestoreId).delete().await()
    }

    private fun LeadDocument.toLead() = Lead(
        id = id.hashCode(), firestoreId = id,
        name = name, phone = phone, address = address,
        objectType = objectType, cameraCount = cameraCount,
        cameraType = cameraType, recorder = recorder,
        status = runCatching { LeadStatus.valueOf(status) }.getOrDefault(LeadStatus.NEW),
        createdAt = createdAt, notes = notes,
        sitePhoto = photoLocalPath.takeIf { it.isNotBlank() }?.let { BitmapFactory.decodeFile(it) }
    )
}
