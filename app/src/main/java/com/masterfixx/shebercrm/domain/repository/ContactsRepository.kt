package com.masterfixx.shebercrm.domain.repository

import com.masterfixx.shebercrm.domain.model.Contact
import kotlinx.coroutines.flow.Flow

/** Domain contract: the domain doesn't know whether data comes from the web or a local cache. */
interface ContactsRepository {
    /** Cached contacts; emits immediately (also offline) and again after every refresh. */
    fun observeContacts(): Flow<List<Contact>>

    /** Loads fresh contacts from the API into the cache. Throws on network or HTTP errors. */
    suspend fun refresh()
}
