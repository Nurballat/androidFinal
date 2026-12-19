package com.masterfixx.shebercrm.data.repository

import com.masterfixx.shebercrm.data.remote.ContactsApiService
import com.masterfixx.shebercrm.domain.model.Contact
import com.masterfixx.shebercrm.domain.repository.ContactsRepository

/** Data layer knows about Retrofit DTOs and maps them into pure domain models. */
class ContactsRepositoryImpl(
    private val api: ContactsApiService
) : ContactsRepository {
    override suspend fun getItems(): List<Contact> {
        val response = api.getContacts()
        return response.users.map { dto ->
            Contact(
                id = dto.id,
                firstName = dto.firstName,
                lastName = dto.lastName,
                email = dto.email,
                phone = dto.phone
            )
        }
    }
}
