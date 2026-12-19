package com.masterfixx.shebercrm.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import com.masterfixx.shebercrm.model.cameraTypes
import com.masterfixx.shebercrm.model.objectTypes
import com.masterfixx.shebercrm.model.recorderTypes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Validation result per field; the UI maps it to a string resource. */
enum class FieldError { REQUIRED, INVALID_PHONE }

data class AddLeadUiState(
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val objectType: String = objectTypes.first(),
    val cameraCount: Int = 4,
    val cameraType: String = cameraTypes.first(),
    val recorder: String = recorderTypes.first(),
    val sitePhoto: Bitmap? = null,
    val nameError: FieldError? = null,
    val phoneError: FieldError? = null,
    val addressError: FieldError? = null
)

class AddLeadViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddLeadUiState())
    val uiState: StateFlow<AddLeadUiState> = _uiState.asStateFlow()

    // Editing a field clears its error, so the message disappears as soon as the user fixes it.
    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun onPhoneChange(value: String) = _uiState.update {
        it.copy(phone = value.filter { ch -> ch.isDigit() || ch in PHONE_SYMBOLS }, phoneError = null)
    }
    fun onAddressChange(value: String) = _uiState.update { it.copy(address = value, addressError = null) }
    fun onObjectTypeChange(value: String) = _uiState.update { it.copy(objectType = value) }
    fun onCameraCountChange(value: Int) = _uiState.update { it.copy(cameraCount = value.coerceIn(1, MAX_CAMERAS)) }
    fun onCameraTypeChange(value: String) = _uiState.update { it.copy(cameraType = value) }
    fun onRecorderChange(value: String) = _uiState.update { it.copy(recorder = value) }

    /** The camera returns null when the user cancels; keep the previous photo in that case. */
    fun onPhotoCaptured(bitmap: Bitmap?) {
        if (bitmap != null) _uiState.update { it.copy(sitePhoto = bitmap) }
    }

    fun onPhotoRemoved() = _uiState.update { it.copy(sitePhoto = null) }

    /** Shows errors under invalid fields. Returns true when the form can be saved. */
    fun validate(): Boolean {
        val state = _uiState.value
        val digits = state.phone.count { it.isDigit() }
        val updated = state.copy(
            nameError = if (state.name.isBlank()) FieldError.REQUIRED else null,
            phoneError = when {
                state.phone.isBlank() -> FieldError.REQUIRED
                digits !in PHONE_DIGITS -> FieldError.INVALID_PHONE
                else -> null
            },
            addressError = if (state.address.isBlank()) FieldError.REQUIRED else null
        )
        _uiState.value = updated
        return listOf(updated.nameError, updated.phoneError, updated.addressError).all { it == null }
    }

    private companion object {
        const val PHONE_SYMBOLS = "+ ()-"
        val PHONE_DIGITS = 10..15
        const val MAX_CAMERAS = 64
    }
}
