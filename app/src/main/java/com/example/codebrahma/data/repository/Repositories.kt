package com.example.codebrahma.data.repository

import com.example.codebrahma.data.model.CodeRequest
import com.example.codebrahma.data.model.NewsArticle
import com.example.codebrahma.data.model.Snippet
import com.example.codebrahma.data.remote.NetworkModule

class SnippetRepository {
    private val api = NetworkModule.snippetApi

    suspend fun listSnippets(): Result<List<Snippet>> = runCatching {
        api.listSnippets().snippets.orEmpty()
    }

    suspend fun addSnippet(title: String, description: String, code: String): Result<Unit> = runCatching {
        api.addSnippet(Snippet(title = title, description = description, code_snippet = code))
    }

    suspend fun updateSnippet(id: Int, title: String, description: String, code: String): Result<Unit> = runCatching {
        api.updateSnippet(Snippet(id = id, title = title, description = description, code_snippet = code))
    }

    suspend fun deleteSnippet(id: Int): Result<Unit> = runCatching {
        api.deleteSnippet(id)
    }
}

class NewsRepository {
    private val api = NetworkModule.newsApi

    suspend fun getNews(): Result<List<NewsArticle>> = runCatching {
        api.getNews()
    }
}

class PythonCompilerRepository {
    private val api = NetworkModule.pythonCompilerApi

    suspend fun runCode(code: String): Result<String> = runCatching {
        api.runPythonCode(CodeRequest(code)).output
    }
}
