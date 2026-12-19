package com.masterfixx.shebercrm.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.masterfixx.shebercrm.ui.theme.Spacing

/** Stateless presentation. It never references Retrofit or the repository. */
@Composable
fun ContactsScreen(
    state: ContactsLoadState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth().padding(horizontal = Spacing.md)) {
        Text(
            "Демонстрационные пользователи DummyJSON — не реальные клиенты SHEBER TECH",
            style = MaterialTheme.typography.bodySmall
        )
        TextButton(
            onClick = onRetry,
            enabled = state !is ContactsLoadState.Loading
        ) { Text("Загрузить из интернета") }

        when (state) {
            ContactsLoadState.Loading -> Box(
                Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            is ContactsLoadState.Error -> Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text("Повторить") }
            }
            is ContactsLoadState.Success -> {
                state.offlineMessage?.let { message ->
                    Text(
                        message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = Spacing.sm)
                    )
                }
                if (state.items.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Контактов нет")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        contentPadding = PaddingValues(bottom = Spacing.lg)
                    ) {
                        items(state.items, key = { it.id }) { contact ->
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(Spacing.md)) {
                                    Text(
                                        "${contact.firstName} ${contact.lastName}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(contact.email)
                                    Text(contact.phone)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
