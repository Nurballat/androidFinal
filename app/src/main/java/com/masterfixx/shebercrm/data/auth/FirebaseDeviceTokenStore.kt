package com.masterfixx.shebercrm.data.auth

import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/** Saves the current installation's FCM token under the signed-in user's document. */
class FirebaseDeviceTokenStore(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val messaging: FirebaseMessaging,
    private val context: Context
) : DeviceTokenStore {
    override suspend fun saveCurrentToken() {
        try {
            saveToken(messaging.token.await())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Log.e(TAG, "Failed to get FCM token", error)
        }
    }

    override suspend fun saveToken(token: String) {
        // Printed before the Firestore write so the test token is still in Logcat
        // if the database rules or network prevent saving it.
        if (isDebuggable()) Log.d(TAG, "FCM_TOKEN=$token")
        val uid = auth.currentUser?.uid ?: run {
            Log.i(TAG, "No signed-in user yet; the token is saved after sign-in")
            return
        }
        try {
            firestore.collection("users").document(uid)
                .set(mapOf("fcmToken" to token), SetOptions.merge()).await()
            Log.i(TAG, "FCM token saved to users/$uid")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Log.e(TAG, "Failed to save FCM token", error)
        }
    }

    private fun isDebuggable(): Boolean =
        context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0

    companion object {
        private const val TAG = "SheberFCM"
    }
}
