package com.masterfixx.shebercrm.presentation.leads

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.masterfixx.shebercrm.R
import com.masterfixx.shebercrm.domain.model.LeadOptions
import com.masterfixx.shebercrm.presentation.components.Section
import com.masterfixx.shebercrm.presentation.theme.SheberCRMTheme
import com.masterfixx.shebercrm.presentation.theme.Spacing
import com.masterfixx.shebercrm.presentation.leads.AddLeadUiState
import com.masterfixx.shebercrm.domain.usecase.FieldError

@Composable
private fun FieldError?.message(): String? = when (this) {
    null -> null
    FieldError.REQUIRED -> null // caller supplies the field-specific "required" text
    FieldError.INVALID_PHONE -> stringResource(R.string.error_phone_invalid)
    FieldError.OUT_OF_RANGE -> stringResource(R.string.error_camera_count)
}

/** Outlined field with its validation message underneath (supportingText). */
@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: FieldError?,
    requiredMessage: String,
    keyboardOptions: KeyboardOptions,
    placeholder: String? = null
) {
    val errorText = if (error == FieldError.REQUIRED) requiredMessage else error.message()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        isError = errorText != null,
        supportingText = errorText?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = keyboardOptions,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    )
}

/** Reusable read-only dropdown for object type, camera type and recorder. */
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
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false })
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
    onSaveClick: () -> Unit
) {
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = onPhotoCaptured
    )
    val textFieldKeyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next)

    // Leaving a filled form (top-bar arrow or system back) asks first, so typed data is not lost by accident.
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
    val onBackAttempt = { if (uiState.hasUnsavedChanges) showDiscardDialog = true else onBackClick() }
    BackHandler(enabled = uiState.hasUnsavedChanges) { showDiscardDialog = true }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackAttempt) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            // Sticky save button: always reachable, also above the keyboard.
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(Modifier.navigationBarsPadding().imePadding()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Button(
                        onClick = onSaveClick,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md)
                            .heightIn(min = Spacing.touchTarget)
                    ) { Text(stringResource(R.string.add_save)) }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            Section(stringResource(R.string.add_section_client)) {
                Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    FormField(
                        value = uiState.name,
                        onValueChange = onNameChange,
                        label = stringResource(R.string.field_name),
                        error = uiState.nameError,
                        requiredMessage = stringResource(R.string.error_name_required),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        )
                    )
                    FormField(
                        value = uiState.phone,
                        onValueChange = onPhoneChange,
                        label = stringResource(R.string.field_phone),
                        error = uiState.phoneError,
                        requiredMessage = stringResource(R.string.error_phone_required),
                        placeholder = stringResource(R.string.field_phone_hint),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
                    )
                }
            }

            Section(stringResource(R.string.add_section_object)) {
                Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    FormField(
                        value = uiState.address,
                        onValueChange = onAddressChange,
                        label = stringResource(R.string.field_address),
                        error = uiState.addressError,
                        requiredMessage = stringResource(R.string.error_address_required),
                        keyboardOptions = textFieldKeyboard.copy(imeAction = ImeAction.Done)
                    )
                    DropdownField(stringResource(R.string.field_object_type), LeadOptions.objectTypes, uiState.objectType, onObjectTypeChange)
                }
            }

            Section(stringResource(R.string.add_section_service)) {
                Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    CameraCounter(uiState.cameraCount, onCameraCountChange)
                    DropdownField(stringResource(R.string.field_camera_type), LeadOptions.cameraTypes, uiState.cameraType, onCameraTypeChange)
                    DropdownField(stringResource(R.string.field_recorder), LeadOptions.recorderTypes, uiState.recorder, onRecorderChange)
                }
            }

            Section(stringResource(R.string.add_section_photo)) {
                AnimatedContent(
                    targetState = uiState.sitePhoto,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "photo",
                    modifier = Modifier.padding(Spacing.md)
                ) { photo ->
                    if (photo != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Image(
                                bitmap = photo.asImageBitmap(),
                                contentDescription = stringResource(R.string.cd_site_photo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                OutlinedButton(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.photo_retake))
                                }
                                TextButton(onClick = onPhotoRemoved, modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.photo_remove), color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Text(
                                stringResource(R.string.photo_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { cameraLauncher.launch(null) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(stringResource(R.string.photo_take), modifier = Modifier.padding(start = Spacing.sm))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.discard_dialog_title)) },
            text = { Text(stringResource(R.string.discard_dialog_message)) },
            confirmButton = {
                TextButton(onClick = { showDiscardDialog = false; onBackClick() }) {
                    Text(stringResource(R.string.action_discard), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text(stringResource(R.string.action_keep_editing)) }
            }
        )
    }
}

@Composable
private fun CameraCounter(count: Int, onCountChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.field_camera_count),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        FilledTonalIconButton(onClick = { onCountChange(count - 1) }, enabled = count > 1) {
            Icon(Icons.Outlined.Remove, contentDescription = stringResource(R.string.cd_decrease_cameras))
        }
        AnimatedContent(targetState = count, label = "cameraCount") { value ->
            Text(
                value.toString(),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .widthIn(min = 40.dp)
                    .padding(horizontal = Spacing.xs),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        FilledTonalIconButton(onClick = { onCountChange(count + 1) }) {
            Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.cd_increase_cameras))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddLeadScreenPreview() {
    SheberCRMTheme {
        AddLeadScreen(
            uiState = AddLeadUiState(phone = "123", phoneError = FieldError.INVALID_PHONE),
            onNameChange = {}, onPhoneChange = {}, onAddressChange = {},
            onObjectTypeChange = {}, onCameraCountChange = {}, onCameraTypeChange = {},
            onRecorderChange = {}, onPhotoCaptured = {}, onPhotoRemoved = {},
            onBackClick = {}, onSaveClick = {}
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
            onBackClick = {}, onSaveClick = {}
        )
    }
}
