package com.example.codebrahma.data.repository

import android.app.Activity
import com.example.codebrahma.data.model.UserProfile
import com.example.codebrahma.data.remote.NetworkModule
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.OAuthCredential
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Handles Firebase Authentication, GitHub OAuth sign-in, and Firestore user profiles.
 */
object AuthRepository {
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    fun currentUser(): FirebaseUser? = auth.currentUser

    fun signOut() {
        auth.signOut()
    }

    suspend fun signInWithGitHub(activity: Activity): Result<UserProfile> = runCatching {
        val provider = OAuthProvider.newBuilder("github.com").apply {
            addCustomParameter("allow_signup", "false")
            scopes = listOf("read:user", "user:email", "public_repo")
        }.build()

        val authResult = auth.pendingAuthResult?.await()
            ?: auth.startActivityForSignInWithProvider(activity, provider).await()

        val user = authResult.user ?: error("Authentication succeeded but user is null")
        val accessToken = (authResult.credential as? OAuthCredential)?.accessToken

        if (!accessToken.isNullOrBlank()) {
            syncGitHubStatsToFirestore(user, accessToken)
        } else {
            saveBasicUser(user)
        }
        getUserProfile(user.uid).getOrThrow()
    }

    suspend fun syncGitHubStatsToFirestore(user: FirebaseUser, accessToken: String) {
        val extended = withContext(Dispatchers.IO) {
            runCatching {
                val authHeader = "token $accessToken"
                val api = NetworkModule.gitHubApi
                val details = api.getUser(authHeader)
                val repos = api.getRepos(authHeader)
                val totalStars = repos.sumOf { it.stargazers_count }
                val username = details.login
                val totalIssues = runCatching {
                    api.searchIssues(authHeader, "author:$username type:issue").totalCount
                }.getOrDefault(0)
                val totalPRs = runCatching {
                    api.searchIssues(authHeader, "author:$username type:pr").totalCount
                }.getOrDefault(0)
                val totalCommits = runCatching {
                    api.searchCommits(authHeader, query = "author:$username").totalCount
                }.getOrDefault(0)

                mapOf(
                    "bio" to (details.bio ?: ""),
                    "company" to (details.company ?: ""),
                    "location" to (details.location ?: ""),
                    "followers" to details.followers,
                    "following" to details.following,
                    "public_repos" to details.public_repos,
                    "public_gists" to details.public_gists,
                    "total_stars" to totalStars,
                    "total_issues" to totalIssues,
                    "total_prs" to totalPRs,
                    "total_commits" to totalCommits,
                    "githubUsername" to username
                )
            }.getOrNull()
        }

        val userData = hashMapOf<String, Any?>(
            "uid" to user.uid,
            "name" to (user.displayName ?: ""),
            "email" to (user.email ?: ""),
            "photoUrl" to user.photoUrl?.toString(),
            "lastLogin" to FieldValue.serverTimestamp()
        )
        if (extended != null) {
            userData.putAll(extended)
        }

        firestore.collection("users").document(user.uid)
            .set(userData, SetOptions.merge())
            .await()
    }

    private suspend fun saveBasicUser(user: FirebaseUser) {
        val userData = hashMapOf<String, Any?>(
            "uid" to user.uid,
            "name" to (user.displayName ?: ""),
            "email" to (user.email ?: ""),
            "photoUrl" to user.photoUrl?.toString(),
            "lastLogin" to FieldValue.serverTimestamp()
        )
        firestore.collection("users").document(user.uid)
            .set(userData, SetOptions.merge())
            .await()
    }

    suspend fun getUserProfile(uid: String): Result<UserProfile> = runCatching {
        val doc = firestore.collection("users").document(uid).get().await()
        UserProfile(
            uid = uid,
            name = doc.getString("name").orEmpty(),
            email = doc.getString("email").orEmpty(),
            organization = doc.getString("organization").orEmpty(),
            focusedArea = doc.getString("focused_area").orEmpty(),
            githubUsername = doc.getString("githubUsername").orEmpty(),
            bio = doc.getString("bio").orEmpty(),
            company = doc.getString("company").orEmpty(),
            location = doc.getString("location").orEmpty(),
            photoUrl = doc.getString("photoUrl"),
            publicRepos = doc.getLong("public_repos") ?: 0L,
            publicGists = doc.getLong("public_gists") ?: 0L,
            followers = doc.getLong("followers") ?: 0L,
            following = doc.getLong("following") ?: 0L,
            totalStars = doc.getLong("total_stars") ?: 0L,
            totalCommits = doc.getLong("total_commits") ?: 0L,
            totalIssues = doc.getLong("total_issues") ?: 0L,
            totalPRs = doc.getLong("total_prs") ?: 0L
        )
    }

    suspend fun updateOnboardingProfile(
        uid: String,
        name: String,
        organization: String,
        focusedArea: String,
        email: String
    ): Result<Unit> = runCatching {
        val data = mapOf(
            "name" to name.trim(),
            "organization" to organization.trim(),
            "focused_area" to focusedArea.trim(),
            "email" to email.trim()
        )
        firestore.collection("users").document(uid)
            .set(data, SetOptions.merge())
            .await()
    }
}
