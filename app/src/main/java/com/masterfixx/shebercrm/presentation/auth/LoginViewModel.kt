package com.masterfixx.shebercrm.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.masterfixx.shebercrm.data.auth.AuthRepository
import com.masterfixx.shebercrm.data.analytics.AnalyticsTracker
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
    val error: String? = null,
    val shouldRequestNotificationPermission: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val analytics: AnalyticsTracker
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        LoginUiState(isAuthenticated = authRepository.currentUserId != null)
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun switchMode() {
        _uiState.update {
            it.copy(isCreateAccount = !it.isCreateAccount, error = null)
        }
    }

    fun submit(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Введите email и пароль.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val creatingAccount = _uiState.value.isCreateAccount
            try {
                if (creatingAccount) {
                    authRepository.signUp(email, password)
                    analytics.event("user_sign_up", "method", "email")
                } else {
                    authRepository.signIn(email, password)
                    analytics.event("user_sign_in", "method", "email")
                }
                _uiState.update { it.copy(isLoading = false, isAuthenticated = true, error = null, shouldRequestNotificationPermission = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.toUserMessage())
                }
            }
        }
    }

    fun onNotificationPermissionHandled() {
        _uiState.update { it.copy(shouldRequestNotificationPermission = false) }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.update { it.copy(isAuthenticated = false, error = null) }
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is FirebaseAuthWeakPasswordException -> "Пароль слишком простой. Используйте минимум 6 символов."
        is FirebaseAuthUserCollisionException -> "Этот email уже зарегистрирован. Войдите в аккаунт."
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> "Неверный email или пароль. Проверьте данные."
        is FirebaseNetworkException -> "Нет подключения к интернету. Попробуйте ещё раз."
        else -> "Не удалось выполнить запрос. Проверьте данные и подключение."
    }
}
