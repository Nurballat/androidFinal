package com.masterfixx.shebercrm.domain.repository

import com.masterfixx.shebercrm.domain.model.Contact

/** Domain contract: the domain doesn't know whether data comes from the web. */
interface ContactsRepository {
    suspend fun getItems(): List<Contact>
}
