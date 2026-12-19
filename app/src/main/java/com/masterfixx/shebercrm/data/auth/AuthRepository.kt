package com.masterfixx.shebercrm.data.auth

/** Authentication contract. UI and ViewModel depend on this interface, not Firebase directly. */
interface AuthRepository {
    val currentUserId: String?
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String)
    fun signOut()
}
