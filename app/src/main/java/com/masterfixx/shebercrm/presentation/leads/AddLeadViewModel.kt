package com.masterfixx.shebercrm.presentation.leads

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import com.masterfixx.shebercrm.domain.model.LeadOptions
import com.masterfixx.shebercrm.domain.model.NewLead
import com.masterfixx.shebercrm.domain.usecase.FieldError
import com.masterfixx.shebercrm.domain.usecase.ValidateLeadUseCase
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AddLeadUiState(
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val objectType: String = LeadOptions.objectTypes.first(),
    val cameraCount: Int = 4,
    val cameraType: String = LeadOptions.cameraTypes.first(),
    val recorder: String = LeadOptions.recorderTypes.first(),
    /** Camera preview shown on the form; converted to JPEG bytes only when saving. */
    val sitePhoto: Bitmap? = null,
    val nameError: FieldError? = null,
    val phoneError: FieldError? = null,
    val addressError: FieldError? = null
) {
    /** True once the user typed or changed anything: leaving the form then asks for confirmation. */
    val hasUnsavedChanges: Boolean
        get() = copy(nameError = null, phoneError = null, addressError = null) != EMPTY

    private companion object {
        val EMPTY = AddLeadUiState()
    }
}

class AddLeadViewModel(private val validateLead: ValidateLeadUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(AddLeadUiState())
    val uiState: StateFlow<AddLeadUiState> = _uiState.asStateFlow()

    // Editing a field clears its error, so the message disappears as soon as the user fixes it.
    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun onPhoneChange(value: String) = _uiState.update {
        it.copy(phone = value.filter { ch -> ch.isDigit() || ch in ValidateLeadUseCase.PHONE_SYMBOLS }, phoneError = null)
    }
    fun onAddressChange(value: String) = _uiState.update { it.copy(address = value, addressError = null) }
    fun onObjectTypeChange(value: String) = _uiState.update { it.copy(objectType = value) }
    fun onCameraCountChange(value: Int) = _uiState.update {
        it.copy(cameraCount = value.coerceIn(LeadOptions.cameraCountRange))
    }
    fun onCameraTypeChange(value: String) = _uiState.update { it.copy(cameraType = value) }
    fun onRecorderChange(value: String) = _uiState.update { it.copy(recorder = value) }

    /** The camera returns null when the user cancels; keep the previous photo in that case. */
    fun onPhotoCaptured(bitmap: Bitmap?) {
        if (bitmap != null) _uiState.update { it.copy(sitePhoto = bitmap) }
    }

    fun onPhotoRemoved() = _uiState.update { it.copy(sitePhoto = null) }

    /**
     * Validates the form with [ValidateLeadUseCase]. Shows errors under invalid fields and
     * returns null, or returns the lead ready to be saved.
     */
    fun submit(): NewLead? {
        val state = _uiState.value
        val lead = NewLead(
            name = state.name, phone = state.phone, address = state.address,
            objectType = state.objectType, cameraCount = state.cameraCount,
            cameraType = state.cameraType, recorder = state.recorder,
            photoJpeg = state.sitePhoto?.toJpeg()
        )
        val result = validateLead(lead)
        _uiState.update { it.copy(nameError = result.name, phoneError = result.phone, addressError = result.address) }
        return lead.takeIf { result.isValid }
    }

    // The camera preview is a small thumbnail, so compressing it on the main thread is cheap.
    private fun Bitmap.toJpeg(): ByteArray =
        ByteArrayOutputStream().also { compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }.toByteArray()

    private companion object {
        const val JPEG_QUALITY = 85
    }
}
