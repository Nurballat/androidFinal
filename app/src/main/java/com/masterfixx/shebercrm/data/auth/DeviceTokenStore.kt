package com.masterfixx.shebercrm.data.auth

/** Keeps the FCM token of this device under the signed-in user's Firestore document. */
interface DeviceTokenStore {
    /** Fetches the current token from FCM and saves it. */
    suspend fun saveCurrentToken()

    /** Saves a token FCM just issued (from [com.masterfixx.shebercrm.PushService.onNewToken]). */
    suspend fun saveToken(token: String)
}
