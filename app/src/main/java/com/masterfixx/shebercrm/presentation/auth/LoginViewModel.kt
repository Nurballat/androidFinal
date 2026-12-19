package com.masterfixx.shebercrm.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterfixx.shebercrm.domain.model.AuthError
import com.masterfixx.shebercrm.domain.model.AuthException
import com.masterfixx.shebercrm.domain.repository.AuthRepository
import com.masterfixx.shebercrm.domain.usecase.AuthenticateUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val isCreateAccount: Boolean = false,
    /** Mapped to text in the UI (see messageRes). */
    val error: AuthError? = null,
    val shouldRequestNotificationPermission: Boolean = false
)

/**
 * Session state for the whole app: activity-scoped, so the nav graph can switch between
 * the login route and the signed-in graph when [LoginUiState.isAuthenticated] changes.
 */
class LoginViewModel(
    private val authRepository: AuthRepository,
    private val authenticate: AuthenticateUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        LoginUiState(isAuthenticated = authRepository.currentUserId != null)
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun switchMode() = _uiState.update { it.copy(isCreateAccount = !it.isCreateAccount, error = null) }

    fun submit(email: String, password: String) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                authenticate(email, password, createAccount = _uiState.value.isCreateAccount)
                _uiState.update {
                    it.copy(isLoading = false, isAuthenticated = true, shouldRequestNotificationPermission = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AuthException) {
                _uiState.update { it.copy(isLoading = false, error = e.error) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = AuthError.UNKNOWN) }
            }
        }
    }

    fun onNotificationPermissionHandled() =
        _uiState.update { it.copy(shouldRequestNotificationPermission = false) }

    fun signOut() {
        authRepository.signOut()
        _uiState.update { it.copy(isAuthenticated = false, error = null) }
    }
}
