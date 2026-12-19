package com.masterfixx.shebercrm.presentation.leads

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.VideoSettings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.masterfixx.shebercrm.R
import com.masterfixx.shebercrm.presentation.components.LoadingState
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.presentation.components.formatLeadDate
import com.masterfixx.shebercrm.presentation.components.rememberLocalPhoto
import com.masterfixx.shebercrm.presentation.components.previewLeads
import com.masterfixx.shebercrm.presentation.components.InfoRow
import com.masterfixx.shebercrm.presentation.components.MessageState
import com.masterfixx.shebercrm.presentation.components.Section
import com.masterfixx.shebercrm.presentation.components.SectionDivider
import com.masterfixx.shebercrm.presentation.components.StatusDot
import com.masterfixx.shebercrm.presentation.components.color
import com.masterfixx.shebercrm.presentation.components.labelRes
import com.masterfixx.shebercrm.presentation.theme.SheberCRMTheme
import com.masterfixx.shebercrm.presentation.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadDetailScreen(
    uiState: LeadDetailUiState,
    onBackClick: () -> Unit,
    onStatusChange: (LeadStatus) -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit = {},
    onOperationErrorShown: () -> Unit = {}
) {
    val lead = uiState.lead
    // Small UI-only state: survives rotation via rememberSaveable.
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(uiState.operationError) {
        uiState.operationError?.let { messageRes ->
            snackbarHostState.showSnackbar(context.getString(messageRes))
            onOperationErrorShown()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (lead != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.cd_delete_lead),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }
        uiState.error?.let { errorRes ->
            MessageState(
                icon = Icons.Outlined.CloudOff,
                title = stringResource(R.string.detail_error_title),
                message = stringResource(errorRes),
                isError = true,
                actionLabel = stringResource(R.string.action_retry),
                onAction = onRetry,
                modifier = Modifier.padding(padding)
            )
            return@Scaffold
        }
        if (lead == null) {
            MessageState(
                Icons.Outlined.SearchOff,
                stringResource(R.string.detail_not_found),
                stringResource(R.string.detail_not_found_message),
                modifier = Modifier.padding(padding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.md)
                .padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            Column(Modifier.padding(top = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(lead.name, style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${lead.objectType} · ${lead.address}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            StatusSelector(selected = lead.status, onSelect = onStatusChange)

            Section(stringResource(R.string.detail_section_client)) {
                InfoRow(stringResource(R.string.detail_phone), lead.phone, icon = Icons.Outlined.Phone)
                SectionDivider()
                InfoRow(stringResource(R.string.detail_created), formatLeadDate(lead.createdAtMillis), icon = Icons.Outlined.CalendarToday)
            }

            Section(stringResource(R.string.detail_section_object)) {
                InfoRow(stringResource(R.string.detail_object_type), lead.objectType, icon = Icons.Outlined.Home)
                SectionDivider()
                InfoRow(stringResource(R.string.detail_address), lead.address, icon = Icons.Outlined.LocationOn)
            }

            Section(stringResource(R.string.detail_section_service)) {
                InfoRow(
                    stringResource(R.string.detail_cameras),
                    lead.cameraCount.toString(),
                    icon = Icons.Outlined.Videocam
                )
                SectionDivider()
                InfoRow(stringResource(R.string.detail_camera_type), lead.cameraType, icon = Icons.Outlined.VideoSettings)
                SectionDivider()
                InfoRow(stringResource(R.string.detail_recorder), lead.recorder, icon = Icons.Outlined.Storage)
            }

            val photo = rememberLocalPhoto(lead.photoPath)
            photo?.let {
                Section(stringResource(R.string.detail_section_photo)) {
                    Image(
                        bitmap = it,
                        contentDescription = stringResource(R.string.cd_site_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                }
            }

            if (lead.notes.isNotBlank()) {
                Section(stringResource(R.string.detail_section_notes)) {
                    Text(
                        lead.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(Spacing.md)
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_dialog_title)) },
            text = { Text(stringResource(R.string.delete_dialog_message)) },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; onDelete() }) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

/** Every status is one tap away; the selected segment carries the status color dot. */
@Composable
private fun StatusSelector(selected: LeadStatus, onSelect: (LeadStatus) -> Unit) {
    Column(Modifier.animateContentSize()) {
        Text(
            stringResource(R.string.detail_status).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = Spacing.xs, bottom = Spacing.sm)
        )
        val statuses = LeadStatus.entries
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            statuses.forEachIndexed { index, status ->
                SegmentedButton(
                    selected = status == selected,
                    onClick = { if (status != selected) onSelect(status) },
                    shape = SegmentedButtonDefaults.itemShape(index, statuses.size),
                    icon = { StatusDot(status.color) },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(
                        stringResource(status.labelRes),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(min = 0.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LeadDetailScreenPreview() {
    SheberCRMTheme {
        LeadDetailScreen(uiState = LeadDetailUiState(isLoading = false, lead = previewLeads[0]), onBackClick = {}, onStatusChange = {}, onDelete = {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LeadDetailScreenPreviewDark() {
    SheberCRMTheme(darkTheme = true) {
        LeadDetailScreen(uiState = LeadDetailUiState(isLoading = false, lead = previewLeads[1]), onBackClick = {}, onStatusChange = {}, onDelete = {})
    }
}
