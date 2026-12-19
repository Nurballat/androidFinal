package com.masterfixx.shebercrm.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.masterfixx.shebercrm.R
import com.masterfixx.shebercrm.model.LeadStatus
import com.masterfixx.shebercrm.model.sampleLeads
import com.masterfixx.shebercrm.ui.components.LeadCard
import com.masterfixx.shebercrm.ui.theme.SheberCRMTheme
import com.masterfixx.shebercrm.ui.theme.Spacing
import com.masterfixx.shebercrm.ui.viewmodel.LeadListUiState
import com.masterfixx.shebercrm.presentation.RemoteContactsUiState
import com.masterfixx.shebercrm.presentation.ContactsScreen

private val filters: List<LeadStatus?> = listOf(null) + LeadStatus.values().toList()

/** STATELESS: receives everything as values and callbacks. No ViewModel or filtering here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadListScreen(
    uiState: LeadListUiState,
    remoteState: RemoteContactsUiState = RemoteContactsUiState(),
    onRemoteOpen: () -> Unit = {},
    onRemoteClose: () -> Unit = {},
    onRemoteRetry: () -> Unit = {},
    onSearchChange: (String) -> Unit,
    onStatusSelected: (LeadStatus?) -> Unit,
    onFavoriteClick: (Int) -> Unit,
    onFavoritesFilterClick: () -> Unit,
    onRetry: () -> Unit,
    onSimulatedErrorChange: (Boolean) -> Unit,
    onLeadClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onOperationErrorShown: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Failed add / status change / delete is a one-off message, not a full-screen error state.
    LaunchedEffect(uiState.operationError) {
        uiState.operationError?.let { message ->
            snackbarHostState.showSnackbar(message)
            onOperationErrorShown()
        }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ic_shield_logo), "SHEBER TECH", Modifier.size(32.dp))
                        Spacer(Modifier.width(Spacing.sm))
                        Text("SHEBER TECH — Заявки")
                    }
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки")
                    }
                    TextButton(onClick = onSignOut) { Text("Выйти") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Добавить заявку")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md, vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Заявки", style = MaterialTheme.typography.headlineSmall)
                Text("${uiState.leads.size} найдено")
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                FilterChip(
                    selected = !remoteState.isOpen,
                    onClick = onRemoteClose,
                    label = { Text("Мои заявки") }
                )
                FilterChip(
                    selected = remoteState.isOpen,
                    onClick = onRemoteOpen,
                    label = { Text("Контакты из API") }
                )
            }
            if (remoteState.isOpen) {
                ContactsScreen(remoteState.loadState, onRemoteRetry, Modifier.weight(1f))
            } else {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                label = { Text("Поиск по имени или адресу") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                items(filters) { status ->
                    FilterChip(
                        selected = !uiState.showFavoritesOnly && uiState.selectedStatus == status,
                        onClick = { onStatusSelected(status) },
                        label = { Text(status?.label ?: "Все") }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.showFavoritesOnly,
                        onClick = onFavoritesFilterClick,
                        label = { Text("Избранные") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Тест ошибки", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.width(16.dp))
                Switch(checked = uiState.simulatedError,
                    onCheckedChange = onSimulatedErrorChange)
                Spacer(Modifier.width(Spacing.sm))
                TextButton(onClick = onRetry) { Text("Обновить") }
            }
            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                uiState.error != null -> {
                    Column(
                        Modifier.fillMaxSize().padding(Spacing.md),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(uiState.error, color = MaterialTheme.colorScheme.error)
                        Button(onClick = onRetry) { Text("Повторить") }
                    }
                }
                uiState.isEmpty -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(if (uiState.showFavoritesOnly) "Избранных заявок пока нет" else "Заявки не найдены")
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        items(uiState.leads, key = { it.id }) { lead ->
                            LeadCard(
                                lead = lead,
                                onClick = { onLeadClick(lead.id) },
                                isFavorite = lead.id in uiState.favoriteIds,
                                onFavoriteClick = { onFavoriteClick(lead.id) }
                            )
                        }
                    }
                }
            }
            } // end local leads mode
        }
    }
}

@Composable
private fun ExamplePreview(state: LeadListUiState) {
    SheberCRMTheme {
        LeadListScreen(
            uiState = state,
            onSearchChange = {},
            onStatusSelected = {},
            onFavoriteClick = {},
            onFavoritesFilterClick = {},
            onRetry = {},
            onSimulatedErrorChange = {},
            onLeadClick = {},
            onAddClick = {}
        )
    }
}

@Preview(name = "01 Loading", showBackground = true)
@Composable
private fun LoadingPreview() = ExamplePreview(LeadListUiState(isLoading = true))

@Preview(name = "02 Content", showBackground = true)
@Composable
private fun ContentPreview() = ExamplePreview(LeadListUiState(leads = sampleLeads, isLoading = false))

@Preview(name = "03 Empty", showBackground = true)
@Composable
private fun EmptyPreview() = ExamplePreview(LeadListUiState(searchQuery = "Нет совпадений", isLoading = false))

@Preview(name = "04 Error", showBackground = true)
@Composable
private fun ErrorPreview() = ExamplePreview(LeadListUiState(error = "Сеть недоступна", isLoading = false))
