package com.pryfinadisp.reportes.ui.reports.create

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pryfinadisp.reportes.core.location.LatLng
import com.pryfinadisp.reportes.core.location.LocationProvider
import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.data.reports.ReportsRepository
import com.pryfinadisp.reportes.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateReportUiState(
    val title: String = "",
    val description: String = "",
    val photoUri: Uri? = null,
    val location: LatLng? = null,
    val locationLoading: Boolean = false,
    val submitting: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

class CreateReportViewModel(
    private val repository: ReportsRepository,
    private val locationProvider: LocationProvider,
) : ViewModel() {

    private val _state = MutableStateFlow(CreateReportUiState())
    val state: StateFlow<CreateReportUiState> = _state.asStateFlow()

    fun onTitleChange(value: String) = _state.update { it.copy(title = value, error = null) }
    fun onDescriptionChange(value: String) = _state.update { it.copy(description = value, error = null) }

    fun onPhotoTaken(uri: Uri?) {
        _state.update { it.copy(photoUri = uri, error = null) }
    }

    fun refreshLocation() {
        if (_state.value.locationLoading) return
        viewModelScope.launch {
            _state.update { it.copy(locationLoading = true) }
            val latLng = locationProvider.currentLocation()
            _state.update { it.copy(location = latLng, locationLoading = false) }
        }
    }

    fun submit(
        titleMissingMessage: String,
        descriptionMissingMessage: String,
        photoMissingMessage: String,
        locationMissingMessage: String,
    ) {
        val current = _state.value
        val validationError = when {
            current.title.isBlank() -> titleMissingMessage
            current.description.isBlank() -> descriptionMissingMessage
            current.photoUri == null -> photoMissingMessage
            current.location == null -> locationMissingMessage
            else -> null
        }
        if (validationError != null) {
            _state.update { it.copy(error = validationError) }
            return
        }

        val photoUri = current.photoUri ?: return
        val location = current.location ?: return

        viewModelScope.launch {
            _state.update { it.copy(submitting = true, error = null) }
            val result = repository.create(
                title = current.title.trim(),
                description = current.description.trim(),
                latitude = location.latitude,
                longitude = location.longitude,
                photoUri = photoUri,
            )
            _state.update {
                when (result) {
                    is ApiResult.Success -> it.copy(submitting = false, success = true)
                    is ApiResult.Failure -> it.copy(submitting = false, error = result.error.message)
                }
            }
        }
    }

    fun consumeSuccess() = _state.update { it.copy(success = false) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CreateReportViewModel(
                    repository = ServiceLocator.reportsRepository,
                    locationProvider = ServiceLocator.locationProvider,
                ) as T
        }
    }
}
