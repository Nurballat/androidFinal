package com.masterfixx.shebercrm.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.masterfixx.shebercrm.domain.model.Contact

/** Room table that caches contacts from the REST API so they can be shown offline. */
@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: Int,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String
)

fun ContactEntity.toDomain() = Contact(
    id = id,
    firstName = firstName,
    lastName = lastName,
    email = email,
    phone = phone
)
