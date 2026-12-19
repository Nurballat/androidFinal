package com.masterfixx.shebercrm

import android.os.Bundle
import android.os.Build
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.compose.koinInject
import com.masterfixx.shebercrm.data.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.presentation.auth.LoginViewModel
import com.masterfixx.shebercrm.ui.screens.auth.LoginScreen
import com.masterfixx.shebercrm.ui.navigation.SheberNavHost
import com.masterfixx.shebercrm.ui.theme.SheberCRMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("SIS4_Activity", "onCreate")
        enableEdgeToEdge()
        setContent {
            SheberCRMTheme {
                val authViewModel: LoginViewModel = koinViewModel()
                val analytics: AnalyticsTracker = koinInject()
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(authState.isAuthenticated) {
                    if (!authState.isAuthenticated) analytics.screen("login")
                }
                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { authViewModel.onNotificationPermissionHandled() }
                LaunchedEffect(authState.shouldRequestNotificationPermission) {
                    if (authState.shouldRequestNotificationPermission) {
                        if (Build.VERSION.SDK_INT >= 33) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            authViewModel.onNotificationPermissionHandled()
                        }
                    }
                }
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
