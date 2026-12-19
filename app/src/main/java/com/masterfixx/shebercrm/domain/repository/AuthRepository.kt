package com.masterfixx.shebercrm.domain.repository

/** Authentication contract. Failures are reported as [com.masterfixx.shebercrm.domain.model.AuthException]. */
interface AuthRepository {
    val currentUserId: String?
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String)
    fun signOut()
}
