package com.masterfixx.shebercrm.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterfixx.shebercrm.domain.model.Contact
import com.masterfixx.shebercrm.domain.repository.ContactsRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

/** Loading is the initial state, before the network request starts. */
sealed interface ContactsLoadState {
    data object Loading : ContactsLoadState
    data class Success(val items: List<Contact>) : ContactsLoadState
    data class Error(val message: String) : ContactsLoadState
}

/** Visibility is only UI navigation state; loaded data uses the sealed states above. */
data class RemoteContactsUiState(
    val isOpen: Boolean = false,
    val loadState: ContactsLoadState = ContactsLoadState.Loading
)

class RemoteContactsViewModel(
    private val repository: ContactsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RemoteContactsUiState())
    val uiState: StateFlow<RemoteContactsUiState> = _uiState.asStateFlow()
    private var loading = false

    fun showContacts() {
        _uiState.value = _uiState.value.copy(isOpen = true)
        // Request on opening; force a new request so airplane-mode demo is meaningful.
        refresh()
    }

    fun showLeads() {
        _uiState.value = _uiState.value.copy(isOpen = false)
    }

    fun refresh() {
        if (loading) return
        viewModelScope.launch {
            loading = true
            _uiState.value = _uiState.value.copy(loadState = ContactsLoadState.Loading)
            try {
                val items = repository.getItems()
                _uiState.value = _uiState.value.copy(loadState = ContactsLoadState.Success(items))
            } catch (e: CancellationException) {
                throw e // Never swallow coroutine cancellation.
            } catch (e: IOException) {
                _uiState.value = _uiState.value.copy(
                    loadState = ContactsLoadState.Error("Нет интернета. Проверьте подключение и нажмите «Повторить».")
                )
            } catch (e: HttpException) {
                _uiState.value = _uiState.value.copy(
                    loadState = ContactsLoadState.Error("Ошибка сервера: HTTP ${e.code()}.")
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    loadState = ContactsLoadState.Error("Не удалось загрузить контакты: ${e.message ?: "неизвестная ошибка"}")
                )
            } finally {
                loading = false
            }
        }
    }
}
