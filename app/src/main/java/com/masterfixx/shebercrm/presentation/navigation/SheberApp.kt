package com.masterfixx.shebercrm.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.masterfixx.shebercrm.presentation.auth.LoginViewModel
import com.masterfixx.shebercrm.presentation.permissions.NotificationPermissionRequest
import com.masterfixx.shebercrm.presentation.settings.SettingsViewModel
import com.masterfixx.shebercrm.presentation.theme.SheberCRMTheme
import com.masterfixx.shebercrm.presentation.theme.isDark
import org.koin.androidx.compose.koinViewModel

/** Root composable: theme from Settings, session state, notification permission and navigation. */
@Composable
fun SheberApp(
    settingsViewModel: SettingsViewModel = koinViewModel(),
    loginViewModel: LoginViewModel = koinViewModel()
) {
    val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val authState by loginViewModel.uiState.collectAsStateWithLifecycle()
    val darkTheme = settings.themeMode.isDark()

    SystemBarsEffect(darkTheme)
    SheberCRMTheme(darkTheme = darkTheme) {
        NotificationPermissionRequest(
            shouldRequest = authState.shouldRequestNotificationPermission,
            onHandled = loginViewModel::onNotificationPermissionHandled
        )
        SheberNavHost(loginViewModel = loginViewModel, isAuthenticated = authState.isAuthenticated)
    }
}
