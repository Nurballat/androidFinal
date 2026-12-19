package com.masterfixx.shebercrm

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.masterfixx.shebercrm.ui.permissions.NotificationPermissionRequest
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import com.masterfixx.shebercrm.data.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.presentation.auth.LoginViewModel
import com.masterfixx.shebercrm.ui.screens.auth.LoginScreen
import com.masterfixx.shebercrm.ui.navigation.SheberNavHost
import com.masterfixx.shebercrm.presentation.settings.SettingsViewModel
import com.masterfixx.shebercrm.ui.theme.SheberCRMTheme
import com.masterfixx.shebercrm.ui.theme.isDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("SIS4_Activity", "onCreate")
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = settings.themeMode.isDark()
            // Status/navigation bar icons follow the app theme (not only the system one),
            // so they stay readable when the user picks a theme in Settings.
            DisposableEffect(darkTheme) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            SheberCRMTheme(darkTheme = darkTheme) {
                val authViewModel: LoginViewModel = koinViewModel()
                val analytics: AnalyticsTracker = koinInject()
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(authState.isAuthenticated) {
                    if (!authState.isAuthenticated) analytics.screen("login")
                }
                NotificationPermissionRequest(
                    shouldRequest = authState.shouldRequestNotificationPermission,
                    onHandled = authViewModel::onNotificationPermissionHandled
                )
                if (authState.isAuthenticated) {
                    SheberNavHost(onSignOut = authViewModel::signOut)
                } else {
                    LoginScreen(
                        uiState = authState,
                        onSubmit = authViewModel::submit,
                        onSwitchMode = authViewModel::switchMode
                    )
                }
            }
        }
    }
    override fun onStart() { super.onStart(); Log.d("SIS4_Activity", "onStart") }
    override fun onResume() { super.onResume(); Log.d("SIS4_Activity", "onResume") }
    override fun onPause() { Log.d("SIS4_Activity", "onPause"); super.onPause() }
    override fun onStop() { Log.d("SIS4_Activity", "onStop"); super.onStop() }
    override fun onDestroy() { Log.d("SIS4_Activity", "onDestroy"); super.onDestroy() }
}
