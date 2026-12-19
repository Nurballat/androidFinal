package com.masterfixx.shebercrm.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterfixx.shebercrm.domain.model.Contact
import com.masterfixx.shebercrm.domain.repository.ContactsRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface ContactsLoadState {
    data object Loading : ContactsLoadState

    /** [offlineMessage] is set when the API failed but cached contacts are shown. */
    data class Success(
        val items: List<Contact>,
        val offlineMessage: String? = null
    ) : ContactsLoadState

    data class Error(val message: String) : ContactsLoadState
}

/** Visibility is only UI navigation state; loaded data uses the sealed states above. */
data class RemoteContactsUiState(
    val isOpen: Boolean = false,
    val loadState: ContactsLoadState = ContactsLoadState.Loading
)

private sealed interface RefreshState {
    data object Idle : RefreshState
    data object Refreshing : RefreshState
    data class Failed(val message: String) : RefreshState
}

/** Room cache result. Until Room's first emission, combine() emits nothing and the UI stays Loading. */
private sealed interface CacheState {
    data class Loaded(val items: List<Contact>) : CacheState
    data class Failed(val message: String) : CacheState
}

class RemoteContactsViewModel(
    private val repository: ContactsRepository
) : ViewModel() {
    private val isOpen = MutableStateFlow(false)
    private val refreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    private var refreshJob: Job? = null

    private val cache = repository.observeContacts()
        .map<List<Contact>, CacheState> { CacheState.Loaded(it) }
        .catch { emit(CacheState.Failed(it.message ?: "Не удалось прочитать кэш")) }

    val uiState: StateFlow<RemoteContactsUiState> =
        combine(isOpen, cache, refreshState) { open, cached, refresh ->
            RemoteContactsUiState(isOpen = open, loadState = toLoadState(cached, refresh))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemoteContactsUiState())

    fun showContacts() {
        isOpen.value = true
        // Cached contacts appear at once; a refresh is started so the airplane-mode demo is meaningful.
        refresh()
    }

    fun showLeads() {
        isOpen.value = false
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            refreshState.value = RefreshState.Refreshing
            try {
                repository.refresh()
                refreshState.value = RefreshState.Idle
            } catch (e: CancellationException) {
                throw e // Never swallow coroutine cancellation.
            } catch (e: Exception) {
                refreshState.update { RefreshState.Failed(e.toUserMessage()) }
            }
        }
    }

    private fun toLoadState(cached: CacheState, refresh: RefreshState): ContactsLoadState =
        when (cached) {
            is CacheState.Failed -> ContactsLoadState.Error(cached.message)
            is CacheState.Loaded -> {
                val items = cached.items
                when {
                    items.isNotEmpty() && refresh is RefreshState.Failed ->
                        ContactsLoadState.Success(items, OFFLINE_MESSAGE)
                    items.isNotEmpty() -> ContactsLoadState.Success(items)
                    refresh is RefreshState.Refreshing -> ContactsLoadState.Loading
                    refresh is RefreshState.Failed -> ContactsLoadState.Error(refresh.message)
                    else -> ContactsLoadState.Success(emptyList())
                }
            }
        }

    private fun Exception.toUserMessage(): String = when (this) {
        is IOException -> "Нет интернета. Проверьте подключение и нажмите «Повторить»."
        is HttpException -> "Ошибка сервера: HTTP ${code()}."
        else -> "Не удалось загрузить контакты: ${message ?: "неизвестная ошибка"}"
    }

    private companion object {
        const val OFFLINE_MESSAGE = "Нет сети — показаны сохранённые контакты"
    }
}
