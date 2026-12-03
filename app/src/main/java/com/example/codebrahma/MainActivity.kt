package com.example.codebrahma

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.codebrahma.ui.auth.AuthDestination
import com.example.codebrahma.ui.auth.AuthViewModel
import com.example.codebrahma.ui.auth.LoginScreen
import com.example.codebrahma.ui.auth.OnboardingProfileScreen
import com.example.codebrahma.ui.navigation.MainScaffold
import com.example.codebrahma.ui.theme.CodeBrahmaTheme

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled gracefully */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()

        setContent {
            CodeBrahmaTheme {
                val authViewModel: AuthViewModel = viewModel()
                val authState by authViewModel.uiState.collectAsState()

                when (authState.destination) {
                    AuthDestination.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    AuthDestination.Login -> {
                        LoginScreen(
                            isBusy = authState.isBusy,
                            errorMessage = authState.errorMessage,
                            onGitHubSignIn = { activity -> authViewModel.signInWithGitHub(activity) }
                        )
                    }

                    AuthDestination.Onboarding -> {
                        OnboardingProfileScreen(
                            initialProfile = authState.userProfile,
                            isBusy = authState.isBusy,
                            errorMessage = authState.errorMessage,
                            onSaveProfile = { name, org, area ->
                                authViewModel.saveOnboardingProfile(name, org, area)
                            }
                        )
                    }

                    AuthDestination.Main -> {
                        MainScaffold(
                            userProfile = authState.userProfile,
                            onRefreshProfile = { authViewModel.checkSession() },
                            onSignOut = { authViewModel.signOut() }
                        )
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
