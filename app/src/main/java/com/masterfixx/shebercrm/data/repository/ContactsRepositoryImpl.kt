package com.masterfixx.shebercrm.data.repository

import com.masterfixx.shebercrm.data.local.ContactDao
import com.masterfixx.shebercrm.data.local.ContactEntity
import com.masterfixx.shebercrm.data.local.toDomain
import com.masterfixx.shebercrm.data.remote.ContactsApiService
import com.masterfixx.shebercrm.data.remote.RemoteContactDto
import com.masterfixx.shebercrm.domain.model.AppError
import com.masterfixx.shebercrm.domain.model.AppException
import com.masterfixx.shebercrm.domain.model.Contact
import com.masterfixx.shebercrm.domain.repository.ContactsRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

/**
 * Offline-first: Room is the single source of truth for the UI.
 * The API only fills the cache; DTOs and entities never leave the data layer.
 */
class ContactsRepositoryImpl(
    private val api: ContactsApiService,
    private val dao: ContactDao
) : ContactsRepository {

    override fun observeContacts(): Flow<List<Contact>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    // Retrofit and Room suspend functions are main-safe: they switch to their own threads.
    override suspend fun refresh() {
        val fresh = try {
            api.getContacts().users.map { it.toEntity() }
        } catch (e: IOException) {
            throw AppException(AppError.NETWORK, e)
        } catch (e: HttpException) {
            throw AppException(AppError.SERVER, e)
        }
        dao.replaceAll(fresh)
    }
}

private fun RemoteContactDto.toEntity() = ContactEntity(
    id = id,
    firstName = firstName,
    lastName = lastName,
    email = email,
    phone = phone
)
