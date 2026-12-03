package com.example.codebrahma.ui.snippets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.codebrahma.data.model.Snippet
import com.example.codebrahma.data.repository.SnippetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SnippetsUiState(
    val snippets: List<Snippet> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SnippetsViewModel(
    private val repository: SnippetRepository = SnippetRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SnippetsUiState(isLoading = true))
    val uiState: StateFlow<SnippetsUiState> = _uiState.asStateFlow()

    init {
        fetchSnippets()
    }

    fun fetchSnippets() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.listSnippets()
                .onSuccess { list ->
                    _uiState.value = SnippetsUiState(snippets = list, isLoading = false)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Failed to load snippets"
                    )
                }
        }
    }

    fun addSnippet(title: String, description: String, code: String) {
        viewModelScope.launch {
            repository.addSnippet(title, description, code)
                .onSuccess { fetchSnippets() }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = e.localizedMessage ?: "Failed to save snippet"
                    )
                }
        }
    }

    fun deleteSnippet(id: Int) {
        viewModelScope.launch {
            repository.deleteSnippet(id)
                .onSuccess { fetchSnippets() }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = e.localizedMessage ?: "Failed to delete snippet"
                    )
                }
        }
    }
}
