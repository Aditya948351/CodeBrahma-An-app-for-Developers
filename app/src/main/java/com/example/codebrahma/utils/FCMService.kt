package com.example.codebrahma.utils

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FCMService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FCM_TOKEN, token)
            .apply()

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance().collection("users").document(uid)
            .set(mapOf("fcm_token" to token), SetOptions.merge())
            .addOnFailureListener { e -> Log.e(TAG, "Failed to update FCM token", e) }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "CodeBrahma"
        val body = remoteMessage.notification?.body ?: remoteMessage.data["body"] ?: return
        NotificationHelper.showNotification(applicationContext, title, body)
    }

    companion object {
        private const val TAG = "FCMService"
        private const val PREFS_NAME = "codebrahma_fcm"
        private const val KEY_FCM_TOKEN = "fcm_token"
    }
}
