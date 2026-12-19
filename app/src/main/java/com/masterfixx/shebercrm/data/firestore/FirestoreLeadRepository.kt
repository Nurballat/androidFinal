package com.masterfixx.shebercrm.data.firestore

import android.content.Context
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.google.firebase.firestore.toObjects
import com.masterfixx.shebercrm.domain.model.AppError
import com.masterfixx.shebercrm.domain.model.AppException
import com.masterfixx.shebercrm.domain.model.Lead
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.domain.model.NewLead
import com.masterfixx.shebercrm.domain.repository.LeadRepository
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Leads live in users/{uid}/leads. Firestore's offline persistence keeps a local copy,
 * so the list also opens without network. Site photos are files in app storage.
 */
class FirestoreLeadRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : LeadRepository {

    private fun leadsCollection() = firestore.collection("users")
        .document(auth.currentUser?.uid ?: throw AppException(AppError.NOT_SIGNED_IN))
        .collection("leads")

    // flow {} defers leadsCollection() until collection, so "not signed in" arrives as a
    // flow error that the ViewModel's catch handles, instead of a crash while building the flow.
    override fun observeLeads(): Flow<List<Lead>> =
        flow { emitAll(leadsCollection().orderBy("createdAtOrder", Query.Direction.DESCENDING).snapshots()) }
            .map { snapshot -> snapshot.toObjects<LeadDocument>().map { it.toDomain() } }
            .catch { throw it.toAppException() }
            .flowOn(ioDispatcher)

    override suspend fun addLead(lead: NewLead) = firestoreCall {
        val photoPath = lead.photoJpeg?.let { savePhoto(it) }.orEmpty()
        leadsCollection().add(lead.toDocument(photoPath, createdAt = System.currentTimeMillis())).await()
        Unit
    }

    override suspend fun updateStatus(id: String, status: LeadStatus) = firestoreCall {
        leadsCollection().document(id).update("status", status.name).await()
        Unit
    }

    override suspend fun deleteLead(lead: Lead) = firestoreCall {
        // Start the delete first: Firestore applies it locally at once and syncs later,
        // so it is not lost if the caller's coroutine is cancelled while waiting.
        val deletion = leadsCollection().document(lead.id).delete()
        lead.photoPath?.let { path -> withContext(ioDispatcher) { File(path).delete() } }
        deletion.await()
        Unit
    }

    private suspend fun savePhoto(jpeg: ByteArray): String = withContext(ioDispatcher) {
        val directory = File(context.filesDir, PHOTO_DIR).apply { mkdirs() }
        File(directory, "lead_${System.currentTimeMillis()}.jpg").apply { writeBytes(jpeg) }.absolutePath
    }

    private suspend fun <T> firestoreCall(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw e.toAppException()
    }

    private fun Throwable.toAppException(): AppException = when (this) {
        is AppException -> this
        is FirebaseNetworkException -> AppException(AppError.NETWORK, this)
        is FirebaseFirestoreException -> when (code) {
            FirebaseFirestoreException.Code.UNAVAILABLE -> AppException(AppError.NETWORK, this)
            FirebaseFirestoreException.Code.UNAUTHENTICATED,
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> AppException(AppError.NOT_SIGNED_IN, this)
            else -> AppException(AppError.SERVER, this)
        }
        else -> AppException(AppError.UNKNOWN, this)
    }

    private companion object {
        const val PHOTO_DIR = "lead_photos"
    }
}
