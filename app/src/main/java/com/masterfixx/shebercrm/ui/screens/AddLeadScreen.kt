package com.masterfixx.shebercrm.ui.screens

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Videocam

import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.MenuAnchorType

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import com.masterfixx.shebercrm.model.cameraTypes
import com.masterfixx.shebercrm.model.objectTypes
import com.masterfixx.shebercrm.model.recorderTypes
import com.masterfixx.shebercrm.ui.components.SectionHeader
import com.masterfixx.shebercrm.ui.theme.SheberCRMTheme
import com.masterfixx.shebercrm.ui.viewmodel.AddLeadUiState
import com.masterfixx.shebercrm.ui.theme.Spacing

// Переиспользуемый dropdown-выбор одного значения из списка (ОБЪЕКТ, камера, регистратор).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLeadScreen(
    uiState: AddLeadUiState,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onObjectTypeChange: (String) -> Unit,
    onCameraCountChange: (Int) -> Unit,
    onCameraTypeChange: (String) -> Unit,
    onRecorderChange: (String) -> Unit,
    onPhotoCaptured: (Bitmap?) -> Unit,
    onPhotoRemoved: () -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: (name: String, phone: String, address: String, objectType: String, cameraCount: Int, cameraType: String, recorder: String, sitePhoto: Bitmap?) -> Unit
) {
    val name = uiState.name
    val phone = uiState.phone
    val address = uiState.address
    val objectType = uiState.objectType
    val cameraCount = uiState.cameraCount
    val cameraType = uiState.cameraType
    val recorder = uiState.recorder
    val sitePhoto = uiState.sitePhoto
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = onPhotoCaptured
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Новая заявка") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Spacing.md)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        SectionHeader("КЛИЕНТ")
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text("Имя клиента") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = onPhoneChange,
                        label = { Text("Номер телефона") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        SectionHeader("ОБЪЕКТ")
                    }
                    OutlinedTextField(
                        value = address,
                        onValueChange = onAddressChange,
                        label = { Text("Адрес") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownField("Тип объекта", objectTypes, objectType, onObjectTypeChange)
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        SectionHeader("ФОТО ОБЪЕКТА")
                    }
                    if (sitePhoto != null) {
                        Image(
                            bitmap = sitePhoto.asImageBitmap(),
                            contentDescription = "Фото объекта",
                            modifier = Modifier.fillMaxWidth().height(190.dp),
                            contentScale = ContentScale.Crop
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            OutlinedButton(
                                onClick = { cameraLauncher.launch(null) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(Spacing.xs))
                                Text("Переснять")
                            }
                            OutlinedButton(
                                onClick = onPhotoRemoved,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(modifier = Modifier.width(Spacing.xs))
                                Text("Удалить")
                            }
                        }
                    } else {
                        Text(
                            "Добавь фото места установки или оборудования",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            Text("Сделать фото")
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        SectionHeader("ВИДЕОНАБЛЮДЕНИЕ")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Количество камер", style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (cameraCount > 1) onCameraCountChange(cameraCount - 1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Уменьшить количество камер")
                            }
                            Text(
                                text = cameraCount.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                            IconButton(
                                onClick = { onCameraCountChange(cameraCount + 1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Увеличить количество камер")
                            }
                        }
                    }

                    DropdownField("Тип камер", cameraTypes, cameraType, onCameraTypeChange)
                    DropdownField("Регистратор", recorderTypes, recorder, onRecorderChange)
                }
            }

            Button(
                onClick = { onSaveClick(name, phone, address, objectType, cameraCount, cameraType, recorder, sitePhoto) },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                enabled = name.isNotBlank() && phone.isNotBlank() && address.isNotBlank()
            ) {
                Text("Создать заявку")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddLeadScreenPreview() {
    SheberCRMTheme {
        AddLeadScreen(
            uiState = AddLeadUiState(),
            onNameChange = {}, onPhoneChange = {}, onAddressChange = {},
            onObjectTypeChange = {}, onCameraCountChange = {}, onCameraTypeChange = {},
            onRecorderChange = {}, onPhotoCaptured = {}, onPhotoRemoved = {},
            onBackClick = {}, onSaveClick = { _, _, _, _, _, _, _, _ -> }
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddLeadScreenPreviewDark() {
    SheberCRMTheme(darkTheme = true) {
        AddLeadScreen(
            uiState = AddLeadUiState(),
            onNameChange = {}, onPhoneChange = {}, onAddressChange = {},
            onObjectTypeChange = {}, onCameraCountChange = {}, onCameraTypeChange = {},
            onRecorderChange = {}, onPhotoCaptured = {}, onPhotoRemoved = {},
            onBackClick = {}, onSaveClick = { _, _, _, _, _, _, _, _ -> }
        )
    }
}