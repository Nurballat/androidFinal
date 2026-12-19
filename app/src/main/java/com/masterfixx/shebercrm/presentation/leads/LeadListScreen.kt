package com.masterfixx.shebercrm.presentation.leads

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.masterfixx.shebercrm.R
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.presentation.components.previewLeads
import com.masterfixx.shebercrm.presentation.contacts.ContactsScreen
import com.masterfixx.shebercrm.presentation.contacts.RemoteContactsUiState
import com.masterfixx.shebercrm.presentation.components.LeadRow
import com.masterfixx.shebercrm.presentation.components.LoadingState
import com.masterfixx.shebercrm.presentation.components.MessageState
import com.masterfixx.shebercrm.presentation.components.SectionDivider
import com.masterfixx.shebercrm.presentation.components.labelRes
import com.masterfixx.shebercrm.presentation.theme.SheberCRMTheme
import com.masterfixx.shebercrm.presentation.theme.Spacing
import com.masterfixx.shebercrm.presentation.leads.LeadListUiState

private val statusFilters: List<LeadStatus?> = listOf(null) + LeadStatus.entries

/** Which body the list shows; AnimatedContent cross-fades between them. */
private enum class ListContent { LOADING, ERROR, EMPTY, ITEMS }

private val LeadListUiState.content: ListContent
    get() = when {
        isLoading -> ListContent.LOADING
        error != null -> ListContent.ERROR
        isEmpty -> ListContent.EMPTY
        else -> ListContent.ITEMS
    }

/** STATELESS: receives everything as values and callbacks. No ViewModel or filtering here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadListScreen(
    uiState: LeadListUiState,
    onSearchChange: (String) -> Unit,
    onStatusSelected: (LeadStatus?) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onFavoritesFilterClick: () -> Unit,
    onRetry: () -> Unit,
    onLeadClick: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    remoteState: RemoteContactsUiState = RemoteContactsUiState(),
    onRemoteOpen: () -> Unit = {},
    onRemoteClose: () -> Unit = {},
    onRemoteRetry: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onOperationErrorShown: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Failed add / status change / delete is a one-off message, not a full-screen error state.
    val context = LocalContext.current
    LaunchedEffect(uiState.operationError) {
        uiState.operationError?.let { messageRes ->
            snackbarHostState.showSnackbar(context.getString(messageRes))
            onOperationErrorShown()
        }
    }
    val listState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.leads_title), style = MaterialTheme.typography.headlineSmall)
                        Text(
                            stringResource(
                                R.string.leads_summary,
                                uiState.totalCount, uiState.newCount, uiState.inProgressCount
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.action_settings))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = !remoteState.isOpen,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                ExtendedFloatingActionButton(
                    onClick = onAddClick,
                    expanded = fabExpanded,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.fab_new_lead)) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SourceSwitcher(
                contactsSelected = remoteState.isOpen,
                onLeadsClick = onRemoteClose,
                onContactsClick = onRemoteOpen
            )
            AnimatedContent(
                targetState = remoteState.isOpen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "source",
                modifier = Modifier.weight(1f)
            ) { contactsOpen ->
                if (contactsOpen) {
                    ContactsScreen(remoteState.loadState, onRemoteRetry)
                } else {
                    LeadsBody(
                        uiState = uiState,
                        listState = listState,
                        onSearchChange = onSearchChange,
                        onStatusSelected = onStatusSelected,
                        onFavoritesFilterClick = onFavoritesFilterClick,
                        onFavoriteClick = onFavoriteClick,
                        onLeadClick = onLeadClick,
                        onRetry = onRetry
                    )
                }
            }
        }
    }
}

@Composable
private fun SourceSwitcher(
    contactsSelected: Boolean,
    onLeadsClick: () -> Unit,
    onContactsClick: () -> Unit
) {
    val labels = listOf(R.string.tab_my_leads, R.string.tab_api_contacts)
    SingleChoiceSegmentedButtonRow(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.md, vertical = Spacing.sm)
    ) {
        labels.forEachIndexed { index, label ->
            SegmentedButton(
                selected = (index == 1) == contactsSelected,
                onClick = if (index == 0) onLeadsClick else onContactsClick,
                shape = SegmentedButtonDefaults.itemShape(index, labels.size),
                icon = {}
            ) { Text(stringResource(label)) }
        }
    }
}

/**
 * One LazyColumn for search, filters and content, so the header scrolls away and the list
 * gets the whole height in landscape. The search field keeps its item key, so typing that
 * switches between results and "nothing found" never loses keyboard focus.
 */
@Composable
private fun LeadsBody(
    uiState: LeadListUiState,
    listState: LazyListState,
    onSearchChange: (String) -> Unit,
    onStatusSelected: (LeadStatus?) -> Unit,
    onFavoritesFilterClick: () -> Unit,
    onFavoriteClick: (String) -> Unit,
    onLeadClick: (String) -> Unit,
    onRetry: () -> Unit
) {
    val content = uiState.content
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        // Bottom padding keeps the last row above the FAB.
        contentPadding = PaddingValues(bottom = Spacing.xxl + Spacing.xl)
    ) {
        item(key = "search") { SearchField(uiState.searchQuery, onSearchChange) }
        item(key = "filters") { FilterRow(uiState, onStatusSelected, onFavoritesFilterClick) }
        if (content == ListContent.ITEMS) {
            items(uiState.leads, key = { it.id }) { lead ->
                Column(Modifier.animateItem()) {
                    LeadRow(
                        lead = lead,
                        isFavorite = lead.id in uiState.favoriteIds,
                        onClick = { onLeadClick(lead.id) },
                        onFavoriteClick = { onFavoriteClick(lead.id) }
                    )
                    SectionDivider()
                }
            }
        } else {
            item(key = "state") {
                AnimatedContent(
                    targetState = content,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "leadsState",
                    modifier = Modifier
                        .fillParentMaxWidth()
                        .fillParentMaxHeight(0.75f)
                        .animateItem()
                ) { state ->
                    StateContent(state, uiState, onRetry)
                }
            }
        }
    }
}

@Composable
private fun StateContent(content: ListContent, uiState: LeadListUiState, onRetry: () -> Unit) {
    when (content) {
        ListContent.LOADING, ListContent.ITEMS -> LoadingState()
        ListContent.ERROR -> MessageState(
            icon = Icons.Outlined.CloudOff,
            title = stringResource(R.string.leads_error_title),
            message = uiState.error?.let { stringResource(it) }.orEmpty(),
            isError = true,
            actionLabel = stringResource(R.string.action_retry),
            onAction = onRetry
        )
        ListContent.EMPTY -> when {
            uiState.showFavoritesOnly -> MessageState(
                Icons.Outlined.FavoriteBorder,
                stringResource(R.string.favorites_empty_title),
                stringResource(R.string.favorites_empty_message)
            )
            uiState.hasActiveFilter -> MessageState(
                Icons.Outlined.SearchOff,
                stringResource(R.string.leads_no_results_title),
                stringResource(R.string.leads_no_results_message)
            )
            else -> MessageState(
                Icons.Outlined.Inbox,
                stringResource(R.string.leads_empty_title),
                stringResource(R.string.leads_empty_message)
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
            AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_clear_search))
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.md)
    )
}

@Composable
private fun FilterRow(
    uiState: LeadListUiState,
    onStatusSelected: (LeadStatus?) -> Unit,
    onFavoritesFilterClick: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        items(statusFilters, key = { it?.name ?: "ALL" }) { status ->
            FilterChip(
                selected = !uiState.showFavoritesOnly && uiState.selectedStatus == status,
                onClick = { onStatusSelected(status) },
                label = { Text(stringResource(status?.labelRes ?: R.string.filter_all)) },
                colors = chipColors()
            )
        }
        item(key = "FAVORITES") {
            FilterChip(
                selected = uiState.showFavoritesOnly,
                onClick = onFavoritesFilterClick,
                label = { Text(stringResource(R.string.filter_favorites)) },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                    )
                },
                colors = chipColors()
            )
        }
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    containerColor = MaterialTheme.colorScheme.surface,
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
)

@Composable
private fun ExamplePreview(state: LeadListUiState, dark: Boolean = false) {
    SheberCRMTheme(darkTheme = dark) {
        LeadListScreen(
            uiState = state,
            onSearchChange = {},
            onStatusSelected = {},
            onFavoriteClick = {},
            onFavoritesFilterClick = {},
            onRetry = {},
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
private fun ContentPreview() = ExamplePreview(
    LeadListUiState(leads = previewLeads, isLoading = false, totalCount = 12, newCount = 6, inProgressCount = 3)
)

@Preview(name = "03 Empty", showBackground = true)
@Composable
private fun EmptyPreview() = ExamplePreview(LeadListUiState(searchQuery = "zzz", isLoading = false))

@Preview(name = "04 Error", showBackground = true)
@Composable
private fun ErrorPreview() = ExamplePreview(LeadListUiState(error = R.string.error_network, isLoading = false))

@Preview(name = "05 Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkPreview() = ExamplePreview(LeadListUiState(leads = previewLeads, isLoading = false), dark = true)
