package com.example.codebrahma.data.model

import com.google.gson.annotations.SerializedName

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val organization: String = "",
    val focusedArea: String = "",
    val githubUsername: String = "",
    val bio: String = "",
    val company: String = "",
    val location: String = "",
    val photoUrl: String? = null,
    val publicRepos: Long = 0L,
    val publicGists: Long = 0L,
    val followers: Long = 0L,
    val following: Long = 0L,
    val totalStars: Long = 0L,
    val totalCommits: Long = 0L,
    val totalIssues: Long = 0L,
    val totalPRs: Long = 0L
) {
    val isComplete: Boolean
        get() = name.isNotBlank() && organization.isNotBlank() && focusedArea.isNotBlank()
}

data class Snippet(
    val id: Int? = null,
    val title: String,
    val description: String,
    val code_snippet: String
)

data class SnippetApiResponse(
    val message: String,
    val snippets: List<Snippet>?
)

data class NewsArticle(
    val source: String,
    val title: String,
    val url: String,
    val image: String?
)

data class GitHubUser(
    val login: String,
    val name: String?,
    val bio: String?,
    val company: String?,
    val location: String?,
    val followers: Int,
    val following: Int,
    val public_repos: Int,
    val public_gists: Int,
    val avatar_url: String?
)

data class GitHubRepo(
    val stargazers_count: Int
)

data class GitHubSearchResponse(
    @SerializedName("total_count") val totalCount: Int
)

data class CodeRequest(val code: String)
data class CodeResponse(val output: String)
data class PackageRequest(val packageName: String)
data class PackageResponse(val output: String)

data class TaskItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val category: String = "General",
    val isDone: Boolean = false
)

data class BookmarkItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val tag: String = "Docs"
)
