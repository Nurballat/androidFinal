package com.masterfixx.shebercrm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/** Android/Firebase creates this service; it is not constructed through Koin. */
class PushService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        Log.i(TAG, "FCM token refreshed")
        if (isDebuggable()) Log.d(TAG, "SIS7_FCM_TOKEN=$token")

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            Log.i(TAG, "No signed-in user yet; token will be saved after sign-in")
            return
        }
        FirebaseFirestore.getInstance().collection("users").document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())
            .addOnSuccessListener { Log.i(TAG, "Refreshed token saved to users/$uid") }
            .addOnFailureListener { error -> Log.e(TAG, "Could not save refreshed FCM token", error) }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.i(TAG, "FCM message received; dataKeys=${message.data.keys}")
        val title = message.notification?.title ?: message.data["title"] ?: "SHEBER CRM"
        val body = message.notification?.body ?: message.data["body"] ?: "Новое уведомление"
        createChannelIfNeeded(this)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Notification permission is not granted; message received but not displayed")
            return
        }
        val notification = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_shield_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(this).notify(
            (System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification
        )
        Log.i(TAG, "Notification displayed")
    }

    private fun isDebuggable(): Boolean =
        applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0

    companion object {
        private const val TAG = "SIS7_FCM"
        const val NOTIFICATION_CHANNEL_ID = "sheber_updates"

        fun createChannelIfNeeded(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    "SHEBER CRM notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Updates about CRM activity" }
                context.getSystemService(NotificationManager::class.java)
                    .createNotificationChannel(channel)
            }
        }
    }
}
