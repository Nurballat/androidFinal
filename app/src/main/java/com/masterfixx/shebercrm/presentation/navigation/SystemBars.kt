package com.masterfixx.shebercrm.presentation.navigation

import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

/**
 * Status/navigation bar icons follow the app theme (not only the system one),
 * so they stay readable when the user picks a theme in Settings.
 */
@Composable
internal fun SystemBarsEffect(darkTheme: Boolean) {
    val activity = LocalActivity.current as? androidx.activity.ComponentActivity ?: return
    LaunchedEffect(darkTheme) {
        val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
