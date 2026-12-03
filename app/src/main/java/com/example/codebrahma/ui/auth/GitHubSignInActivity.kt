package com.example.codebrahma.ui.auth

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.codebrahma.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.OAuthCredential
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.launch

/**
 * Handles manual GitHub OAuth resync from Profile screen without hardcoding any client secrets.
 */
class GitHubSignInActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        val provider = OAuthProvider.newBuilder("github.com").apply {
            addCustomParameter("allow_signup", "false")
            scopes = listOf("read:user", "user:email", "public_repo")
        }.build()

        auth.startActivityForSignInWithProvider(this, provider)
            .addOnSuccessListener { result ->
                val user = result.user
                val token = (result.credential as? OAuthCredential)?.accessToken
                if (user != null && !token.isNullOrBlank()) {
                    lifecycleScope.launch {
                        runCatching { AuthRepository.syncGitHubStatsToFirestore(user, token) }
                            .onFailure { Log.e(TAG, "Failed to sync GitHub stats", it) }
                        finish()
                    }
                } else {
                    finish()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "GitHub sign-in failed", e)
                finish()
            }
    }

    companion object {
        private const val TAG = "GitHubSignInActivity"
    }
}
