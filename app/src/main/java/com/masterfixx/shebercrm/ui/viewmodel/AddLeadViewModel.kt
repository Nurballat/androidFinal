package com.masterfixx.shebercrm.ui.viewmodel

import android.graphics.Bitmap

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.masterfixx.shebercrm.model.objectTypes
import com.masterfixx.shebercrm.model.cameraTypes
import com.masterfixx.shebercrm.model.recorderTypes

data class AddLeadUiState(
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val objectType: String = objectTypes.first(),
    val cameraCount: Int = 4,
    val cameraType: String = cameraTypes.first(),
    val recorder: String = recorderTypes.first(),
    val sitePhoto: Bitmap? = null
)

class AddLeadViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddLeadUiState())
    val uiState: StateFlow<AddLeadUiState> = _uiState.asStateFlow()
    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value) }
    fun onAddressChange(value: String) = _uiState.update { it.copy(address = value) }
    fun onObjectTypeChange(value: String) = _uiState.update { it.copy(objectType = value) }
    fun onCameraCountChange(value: Int) = _uiState.update { it.copy(cameraCount = value.coerceAtLeast(1)) }
    fun onCameraTypeChange(value: String) = _uiState.update { it.copy(cameraType = value) }
    fun onRecorderChange(value: String) = _uiState.update { it.copy(recorder = value) }
    fun onPhotoCaptured(bitmap: Bitmap?) = _uiState.update { it.copy(sitePhoto = bitmap) }
    fun onPhotoRemoved() = _uiState.update { it.copy(sitePhoto = null) }
}
