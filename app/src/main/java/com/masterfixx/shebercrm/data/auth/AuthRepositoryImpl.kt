package com.masterfixx.shebercrm.data.auth

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val deviceTokenStore: DeviceTokenStore
) : AuthRepository {
    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        deviceTokenStore.saveCurrentToken()
    }

    override suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
        deviceTokenStore.saveCurrentToken()
    }

    override fun signOut() = auth.signOut()
}
