package com.example.codebrahma.data.remote

import com.example.codebrahma.BuildConfig
import com.example.codebrahma.data.model.CodeRequest
import com.example.codebrahma.data.model.CodeResponse
import com.example.codebrahma.data.model.GitHubRepo
import com.example.codebrahma.data.model.GitHubSearchResponse
import com.example.codebrahma.data.model.GitHubUser
import com.example.codebrahma.data.model.NewsArticle
import com.example.codebrahma.data.model.PackageRequest
import com.example.codebrahma.data.model.PackageResponse
import com.example.codebrahma.data.model.Snippet
import com.example.codebrahma.data.model.SnippetApiResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface NewsApiService {
    @GET("news")
    suspend fun getNews(): List<NewsArticle>
}

interface SnippetApiService {
    @POST("/add_snippet")
    suspend fun addSnippet(@Body snippet: Snippet): SnippetApiResponse

    @GET("/list_snippets")
    suspend fun listSnippets(): SnippetApiResponse

    @PUT("/update_snippet")
    suspend fun updateSnippet(@Body snippet: Snippet): SnippetApiResponse

    @DELETE("/delete_snippet")
    suspend fun deleteSnippet(@Query("id") id: Int): SnippetApiResponse
}

interface PythonCompilerApiService {
    @POST("/run")
    suspend fun runPythonCode(@Body request: CodeRequest): CodeResponse

    @POST("/install")
    suspend fun installPythonPackage(@Body request: PackageRequest): PackageResponse
}

interface GitHubApiService {
    @GET("user")
    suspend fun getUser(@Header("Authorization") token: String): GitHubUser

    @GET("user/repos")
    suspend fun getRepos(
        @Header("Authorization") token: String,
        @Query("per_page") perPage: Int = 100
    ): List<GitHubRepo>

    @GET("search/issues")
    suspend fun searchIssues(
        @Header("Authorization") token: String,
        @Query("q") query: String
    ): GitHubSearchResponse

    @GET("search/commits")
    suspend fun searchCommits(
        @Header("Authorization") token: String,
        @Header("Accept") accept: String = "application/vnd.github.cloak-preview",
        @Query("q") query: String
    ): GitHubSearchResponse
}

/**
 * Centralized network module sharing a single OkHttpClient across all API services.
 */
object NetworkModule {

    private val okHttpClient: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            builder.addInterceptor(logging)
        }
        builder.build()
    }

    private fun createRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val newsApi: NewsApiService by lazy {
        createRetrofit("https://starkbyte45896-coding-news-scrapping.hf.space/")
            .create(NewsApiService::class.java)
    }

    val snippetApi: SnippetApiService by lazy {
        createRetrofit("https://raviai.onrender.com/")
            .create(SnippetApiService::class.java)
    }

    val pythonCompilerApi: PythonCompilerApiService by lazy {
        createRetrofit("https://apis-qgxq.onrender.com/")
            .create(PythonCompilerApiService::class.java)
    }

    val gitHubApi: GitHubApiService by lazy {
        createRetrofit("https://api.github.com/")
            .create(GitHubApiService::class.java)
    }
}
