package com.pryfinadisp.reportes.ui.reports.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.data.auth.AuthRepository
import com.pryfinadisp.reportes.data.reports.ReportDto
import com.pryfinadisp.reportes.data.reports.ReportsRepository
import com.pryfinadisp.reportes.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportsListUiState(
    val loading: Boolean = true,
    val reports: List<ReportDto> = emptyList(),
    val error: String? = null,
)

class ReportsListViewModel(
    private val repository: ReportsRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ReportsListUiState())
    val state: StateFlow<ReportsListUiState> = _state.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.list()) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, reports = result.data, error = null)
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(loading = false, error = result.error.message)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ReportsListViewModel(
                    repository = ServiceLocator.reportsRepository,
                    authRepository = ServiceLocator.authRepository,
                ) as T
        }
    }
}
