package com.masterfixx.shebercrm.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.masterfixx.shebercrm.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = Blue600,
    onPrimary = Color.White,
    primaryContainer = Blue50,
    onPrimaryContainer = Blue900,
    secondary = Zinc600,
    onSecondary = Color.White,
    secondaryContainer = Zinc100,
    onSecondaryContainer = Zinc900,
    background = Zinc50,
    onBackground = Zinc900,
    surface = Color.White,
    onSurface = Zinc900,
    surfaceVariant = Zinc100,
    onSurfaceVariant = Zinc500,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Zinc50,
    surfaceContainer = Zinc100,
    surfaceContainerHigh = Zinc100,
    surfaceContainerHighest = Zinc200,
    outline = Zinc300,
    outlineVariant = Zinc200,
    error = Red600,
    onError = Color.White,
    errorContainer = Red50,
    onErrorContainer = Red600
)

private val DarkColors = darkColorScheme(
    primary = Blue300,
    onPrimary = Blue900,
    primaryContainer = Blue900,
    onPrimaryContainer = Blue50,
    secondary = Ink400,
    onSecondary = Ink950,
    secondaryContainer = Ink800,
    onSecondaryContainer = Ink100,
    background = Ink950,
    onBackground = Ink100,
    surface = Ink900,
    onSurface = Ink100,
    surfaceVariant = Ink850,
    onSurfaceVariant = Ink400,
    surfaceContainerLowest = Ink950,
    surfaceContainerLow = Ink900,
    surfaceContainer = Ink850,
    surfaceContainerHigh = Ink800,
    surfaceContainerHighest = Ink700,
    outline = Ink700,
    outlineVariant = Ink800,
    error = Red300,
    onError = Red950,
    errorContainer = Red950,
    onErrorContainer = Red300
)

/** Colors for lead statuses; not part of Material's scheme, so provided separately. */
@Immutable
data class StatusColors(val new: Color, val inProgress: Color, val installed: Color)

private val LightStatusColors = StatusColors(StatusBlue, StatusAmber, StatusGreen)
private val DarkStatusColors = StatusColors(StatusBlue, StatusAmber, StatusGreenDark)

private val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

object SheberTheme {
    val statusColors: StatusColors
        @Composable @ReadOnlyComposable get() = LocalStatusColors.current
}

@Composable
fun SheberCRMTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalStatusColors provides if (darkTheme) DarkStatusColors else LightStatusColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

/** Resolves the theme saved in DataStore; SYSTEM follows the device setting. */
@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}
