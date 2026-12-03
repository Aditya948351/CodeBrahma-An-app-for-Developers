package com.example.codebrahma.ui.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.codebrahma.data.model.UserProfile
import com.example.codebrahma.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthDestination {
    data object Loading : AuthDestination
    data object Login : AuthDestination
    data object Onboarding : AuthDestination
    data object Main : AuthDestination
}

data class AuthUiState(
    val destination: AuthDestination = AuthDestination.Loading,
    val userProfile: UserProfile? = null,
    val isBusy: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    fun checkSession() {
        val user = AuthRepository.currentUser()
        if (user == null) {
            _uiState.value = AuthUiState(destination = AuthDestination.Login)
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(destination = AuthDestination.Loading, errorMessage = null)
            AuthRepository.getUserProfile(user.uid)
                .onSuccess { profile ->
                    _uiState.value = AuthUiState(
                        destination = if (profile.isComplete) AuthDestination.Main else AuthDestination.Onboarding,
                        userProfile = profile
                    )
                }
                .onFailure {
                    _uiState.value = AuthUiState(
                        destination = AuthDestination.Onboarding,
                        userProfile = UserProfile(uid = user.uid, email = user.email.orEmpty(), name = user.displayName.orEmpty())
                    )
                }
        }
    }

    fun signInWithGitHub(activity: Activity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBusy = true, errorMessage = null)
            AuthRepository.signInWithGitHub(activity)
                .onSuccess { profile ->
                    _uiState.value = AuthUiState(
                        destination = if (profile.isComplete) AuthDestination.Main else AuthDestination.Onboarding,
                        userProfile = profile,
                        isBusy = false
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isBusy = false,
                        errorMessage = e.localizedMessage ?: "GitHub sign-in failed"
                    )
                }
        }
    }

    fun saveOnboardingProfile(name: String, organization: String, focusedArea: String) {
        val user = AuthRepository.currentUser() ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBusy = true, errorMessage = null)
            val email = user.email ?: _uiState.value.userProfile?.email.orEmpty()
            AuthRepository.updateOnboardingProfile(user.uid, name, organization, focusedArea, email)
                .onSuccess {
                    checkSession()
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isBusy = false,
                        errorMessage = e.localizedMessage ?: "Failed to save profile"
                    )
                }
        }
    }

    fun signOut() {
        AuthRepository.signOut()
        _uiState.value = AuthUiState(destination = AuthDestination.Login)
    }
}
