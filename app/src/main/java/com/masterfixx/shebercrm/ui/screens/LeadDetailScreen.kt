package com.masterfixx.shebercrm.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.masterfixx.shebercrm.model.Lead
import com.masterfixx.shebercrm.model.LeadStatus
import com.masterfixx.shebercrm.model.sampleLeads
import com.masterfixx.shebercrm.ui.components.SectionHeader
import com.masterfixx.shebercrm.ui.components.StatusChip
import com.masterfixx.shebercrm.ui.theme.SheberCRMTheme
import com.masterfixx.shebercrm.ui.theme.Spacing
import androidx.compose.ui.unit.dp

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadDetailScreen(
    leadId: Int,
    lead: Lead?,
    onBackClick: () -> Unit,
    onStatusChange: (LeadStatus) -> Unit = {},
    onDelete: () -> Unit = {}
) {

    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Заявка #${leadId}") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        if (lead == null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.md)) {
                Text("Заявка не найдена")
            }
            return@Scaffold
        }

        val nextStatus = when (lead.status) {
            LeadStatus.NEW -> LeadStatus.IN_PROGRESS
            LeadStatus.IN_PROGRESS -> LeadStatus.INSTALLED
            LeadStatus.INSTALLED -> LeadStatus.NEW
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Spacing.md)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Изменить статус", style = MaterialTheme.typography.titleSmall)
                    Button(onClick = { onStatusChange(nextStatus) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Следующий: ${nextStatus.label}")
                    }
                    TextButton(onClick = { showDeleteDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Удалить заявку", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Spacing.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            SectionHeader("КЛИЕНТ")
                        }
                        StatusChip(status = lead.status)
                    }
                    Text(lead.name, style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.width(16.dp))
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Text(lead.phone, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Spacing.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        SectionHeader("ОБЪЕКТ")
                    }
                    Text(lead.objectType, style = MaterialTheme.typography.titleMedium)
                    Text(lead.address, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Spacing.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        SectionHeader("УСЛУГА")
                    }
                    Text("Установка видеонаблюдения", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.width(Spacing.sm))
                    InfoRow("Количество камер", lead.cameraCount.toString())
                    InfoRow("Тип камеры", lead.cameraType)
                    InfoRow("Регистратор", lead.recorder)
                }
            }

            if (lead.sitePhoto != null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(Spacing.md)) {
                        SectionHeader("ФОТО ОБЪЕКТА")
                        Image(
                            bitmap = lead.sitePhoto.asImageBitmap(),
                            contentDescription = "Фото объекта",
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            if (lead.notes.isNotBlank()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(Spacing.md)) {
                        SectionHeader("КОММЕНТАРИЙ")
                        Text(lead.notes, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить заявку?") },
            text = { Text("Заявка будет удалена из облачной базы.") },
            confirmButton = { TextButton(onClick = { showDeleteDialog = false; onDelete() }) { Text("Удалить") } },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Отмена") } }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LeadDetailScreenPreview() {
    SheberCRMTheme {
        LeadDetailScreen(leadId = 1, lead = sampleLeads[0], onBackClick = {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LeadDetailScreenPreviewDark() {
    SheberCRMTheme(darkTheme = true) {
        LeadDetailScreen(leadId = 2, lead = sampleLeads[1], onBackClick = {})
    }
}