package com.pryfinadisp.reportes.ui.reports.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.data.reports.ReportDto
import com.pryfinadisp.reportes.data.reports.ReportsRepository
import com.pryfinadisp.reportes.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportDetailUiState(
    val loading: Boolean = true,
    val report: ReportDto? = null,
    val error: String? = null,
)

class ReportDetailViewModel(
    private val repository: ReportsRepository,
    private val reportId: Int,
) : ViewModel() {

    private val _state = MutableStateFlow(ReportDetailUiState())
    val state: StateFlow<ReportDetailUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.get(reportId)) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, report = result.data, error = null)
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(loading = false, error = result.error.message)
                }
            }
        }
    }

    companion object {
        fun factory(reportId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ReportDetailViewModel(
                    repository = ServiceLocator.reportsRepository,
                    reportId = reportId,
                )
            }
        }
    }
}
