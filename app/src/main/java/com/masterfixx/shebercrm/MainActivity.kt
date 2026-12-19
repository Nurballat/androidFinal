package com.masterfixx.shebercrm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.masterfixx.shebercrm.presentation.navigation.SheberApp

/** Single activity: only hosts Compose. Screens, state and navigation live in presentation/. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SheberApp() }
    }
}
