package com.masterfixx.shebercrm.domain.model

/** App's own model. No Retrofit, JSON or Android dependencies. */
data class Contact(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String
)
