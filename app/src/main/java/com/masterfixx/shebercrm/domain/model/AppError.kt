package com.masterfixx.shebercrm.domain.model

/** Error kinds the UI can explain to the user. Data sources translate their exceptions into these. */
enum class AppError { NETWORK, SERVER, NOT_SIGNED_IN, UNKNOWN }

/** Thrown by repositories so upper layers never depend on Retrofit, Firebase or IO exception types. */
class AppException(val error: AppError, cause: Throwable? = null) : Exception(error.name, cause)

fun Throwable.toAppError(): AppError = (this as? AppException)?.error ?: AppError.UNKNOWN

/** Reasons sign-in or sign-up can fail. */
enum class AuthError { EMPTY_FIELDS, INVALID_CREDENTIALS, EMAIL_IN_USE, WEAK_PASSWORD, NETWORK, UNKNOWN }

class AuthException(val error: AuthError, cause: Throwable? = null) : Exception(error.name, cause)
