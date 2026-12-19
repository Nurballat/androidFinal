package com.masterfixx.shebercrm.ui.permissions

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Requests POST_NOTIFICATIONS (Android 13+) when [shouldRequest] becomes true.
 * Deny -> an explanation dialog with "Allow" (asks again) or, if the system no longer
 * shows its dialog, "Open settings". Allow -> push notifications from PushService are shown.
 */
@Composable
fun NotificationPermissionRequest(shouldRequest: Boolean, onHandled: () -> Unit) {
    val context = LocalContext.current
    var showRationale by rememberSaveable { mutableStateOf(false) }
    var permanentlyDenied by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showRationale = false
        } else {
            // After a second denial the system stops showing its dialog; only Settings can help.
            permanentlyDenied = context.findActivity()?.shouldShowRequestPermissionRationale(
                Manifest.permission.POST_NOTIFICATIONS
            ) == false
            showRationale = true
        }
        onHandled()
    }

    LaunchedEffect(shouldRequest) {
        if (!shouldRequest) return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onHandled()
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text("Уведомления выключены") },
            text = {
                Text(
                    "Без разрешения приложение не сможет сообщать о новых заявках и " +
                        "изменениях статуса. Вы можете включить уведомления в любой момент."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    if (permanentlyDenied) {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        )
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }) { Text(if (permanentlyDenied) "Открыть настройки" else "Разрешить") }
            },
            dismissButton = {
                TextButton(onClick = { showRationale = false }) { Text("Не сейчас") }
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
