package com.example.ballighandroidapp.features.official.dashboard.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.helpers.local.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OfficialDashboardUiState(
    val newReports: List<ReportEntity> = emptyList(),
    val inProgressReports: List<ReportEntity> = emptyList(),
    val resolvedReports: List<ReportEntity> = emptyList(),
    val totalNew: Int = 0,
    val totalInProgress: Int = 0,
    val totalResolved: Int = 0,
    val isLoading: Boolean = false
)

@HiltViewModel
class OfficialDashboardViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OfficialDashboardUiState())
    val state: StateFlow<OfficialDashboardUiState> = _state.asStateFlow()

    init {
        loadAllReports()
    }

    fun loadAllReports() {
        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            reportRepository.getReportsByStatus(1).collect { underReview ->
                _state.update {
                    it.copy(
                        newReports = underReview,
                        totalNew = underReview.size,
                        isLoading = false
                    )
                }
            }
        }

        viewModelScope.launch {
            reportRepository.getReportsByStatus(2).collect { inProgress ->
                _state.update {
                    it.copy(
                        inProgressReports = inProgress,
                        totalInProgress = inProgress.size
                    )
                }
            }
        }

        viewModelScope.launch {
            reportRepository.getReportsByStatus(3).collect { solved ->
                _state.update {
                    it.copy(
                        resolvedReports = solved,
                        totalResolved = solved.size
                    )
                }
            }
        }
    }

    fun updateReportStatus(reportId: Int, newStatus: Int) {
        viewModelScope.launch {
            try {
                val report = reportRepository.getReportById(reportId) ?: return@launch
                reportRepository.updateReport(report.copy(status = newStatus))
            } catch (_: Exception) {}
        }
    }
}
