package com.masterfixx.shebercrm.presentation.navigation

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

/**
 * Status/navigation bar icons follow the app theme (not only the system one),
 * so they stay readable when the user picks a theme in Settings.
 */
@Composable
internal fun SystemBarsEffect(darkTheme: Boolean) {
    val activity = LocalContext.current as? ComponentActivity ?: return
    LaunchedEffect(darkTheme) {
        val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
