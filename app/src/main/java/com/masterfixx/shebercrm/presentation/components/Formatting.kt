package com.masterfixx.shebercrm.presentation.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.masterfixx.shebercrm.R
import com.masterfixx.shebercrm.domain.model.AppError
import com.masterfixx.shebercrm.domain.model.AuthError
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Domain error → user-facing text. ViewModels keep the enum; only the UI resolves strings. */
@StringRes
fun AppError.messageRes(): Int = when (this) {
    AppError.NETWORK -> R.string.error_network
    AppError.SERVER -> R.string.error_server
    AppError.NOT_SIGNED_IN -> R.string.error_not_signed_in
    AppError.UNKNOWN -> R.string.error_unknown
}

@StringRes
fun AuthError.messageRes(): Int = when (this) {
    AuthError.EMPTY_FIELDS -> R.string.auth_error_empty
    AuthError.INVALID_CREDENTIALS -> R.string.auth_error_invalid
    AuthError.EMAIL_IN_USE -> R.string.auth_error_email_in_use
    AuthError.WEAK_PASSWORD -> R.string.auth_error_weak_password
    AuthError.NETWORK -> R.string.auth_error_network
    AuthError.UNKNOWN -> R.string.auth_error_unknown
}

private val dayMonth = DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru"))
private val dayMonthYear = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru"))

/** "Сегодня", "Вчера", "12 декабря" or, for other years, "12 декабря 2025". */
@Composable
fun formatLeadDate(epochMillis: Long): String {
    val today = stringResource(R.string.date_today)
    val yesterday = stringResource(R.string.date_yesterday)
    return remember(epochMillis, today) {
        val zone = ZoneId.systemDefault()
        val date = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
        val now = LocalDate.now(zone)
        when {
            date == now -> today
            date == now.minusDays(1) -> yesterday
            date.year == now.year -> date.format(dayMonth)
            else -> date.format(dayMonthYear)
        }
    }
}
