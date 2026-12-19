package com.masterfixx.shebercrm.presentation.contacts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.masterfixx.shebercrm.R
import com.masterfixx.shebercrm.domain.model.Contact
import com.masterfixx.shebercrm.presentation.components.LoadingState
import com.masterfixx.shebercrm.presentation.components.MessageState
import com.masterfixx.shebercrm.presentation.components.SectionDivider
import com.masterfixx.shebercrm.presentation.theme.Spacing

/** Stateless presentation. It never references Retrofit, Room or the repository. */
@Composable
fun ContactsScreen(
    state: ContactsLoadState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = Spacing.md, end = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.contacts_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry, enabled = state !is ContactsLoadState.Loading) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(stringResource(R.string.contacts_refresh), modifier = Modifier.padding(start = Spacing.xs))
            }
        }

        when (state) {
            ContactsLoadState.Loading -> LoadingState()
            is ContactsLoadState.Error -> MessageState(
                icon = Icons.Outlined.CloudOff,
                title = stringResource(R.string.contacts_error_title),
                message = stringResource(state.messageRes),
                isError = true,
                actionLabel = stringResource(R.string.action_retry),
                onAction = onRetry
            )
            is ContactsLoadState.Success -> Column(Modifier.fillMaxSize()) {
                AnimatedVisibility(visible = state.isOffline) {
                    OfflineBanner(stringResource(R.string.contacts_offline))
                }
                if (state.items.isEmpty()) {
                    MessageState(
                        Icons.Outlined.Contacts,
                        stringResource(R.string.contacts_empty_title),
                        stringResource(R.string.contacts_empty_message)
                    )
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = Spacing.lg)) {
                        items(state.items, key = { it.id }) { contact ->
                            Column(Modifier.animateItem()) {
                                ContactRow(contact)
                                SectionDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineBanner(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.md, vertical = Spacing.xs)
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Icon(
                Icons.Outlined.WifiOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp)
            )
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun ContactRow(contact: Contact) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.md, vertical = Spacing.md - Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        // Initials avatar: neutral, so the accent color stays reserved for actions.
        Box(
            Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "${contact.firstName.take(1)}${contact.lastName.take(1)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                "${contact.firstName} ${contact.lastName}",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${contact.phone} · ${contact.email}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
