package com.example.codebrahma

import android.app.Application
import com.example.codebrahma.utils.NotificationHelper
import com.google.firebase.FirebaseApp

/**
 * Application entry point for CodeBrahma.
 * Initializes Firebase and creates default notification channels.
 */
class CodeBrahmaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        NotificationHelper.createNotificationChannel(this)
    }
}
