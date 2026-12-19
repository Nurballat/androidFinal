package com.masterfixx.shebercrm.domain.usecase

import com.masterfixx.shebercrm.domain.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.domain.model.AuthError
import com.masterfixx.shebercrm.domain.model.AuthException
import com.masterfixx.shebercrm.domain.repository.AuthRepository

/** Signs in or creates an account with email and password. */
class AuthenticateUseCase(
    private val repository: AuthRepository,
    private val analytics: AnalyticsTracker
) {
    /** @throws AuthException with [AuthError.EMPTY_FIELDS] before any network call when a field is blank. */
    suspend operator fun invoke(email: String, password: String, createAccount: Boolean) {
        if (email.isBlank() || password.isBlank()) throw AuthException(AuthError.EMPTY_FIELDS)
        if (createAccount) {
            repository.signUp(email.trim(), password)
            analytics.event("user_sign_up", "method", "email")
        } else {
            repository.signIn(email.trim(), password)
            analytics.event("user_sign_in", "method", "email")
        }
    }
}
