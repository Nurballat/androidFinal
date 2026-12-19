package com.masterfixx.shebercrm.data.remote

import retrofit2.http.GET

/** DTOs match the JSON keys returned by https://dummyjson.com/users?limit=12 */
data class RemoteContactDto(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String
)

data class ContactsResponseDto(val users: List<RemoteContactDto>)

interface ContactsApiService {
    @GET("users?limit=12")
    suspend fun getContacts(): ContactsResponseDto
}

