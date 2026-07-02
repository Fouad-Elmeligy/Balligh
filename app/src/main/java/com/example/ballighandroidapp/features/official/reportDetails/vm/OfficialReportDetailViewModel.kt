package com.example.ballighandroidapp.features.official.reportDetails.vm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.helpers.local.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OfficialReportDetailUiState(
    val report: ReportEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showStatusDialog: Boolean = false,
    val showEscalateDialog: Boolean = false,
    val escalateReason: String = "",
    val statusUpdated: Boolean = false
)

@HiltViewModel
class OfficialReportDetailViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    var state by mutableStateOf(OfficialReportDetailUiState())
        private set

    fun loadReport(reportId: Int) {
        state = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val report = reportRepository.getReportById(reportId)
                state = state.copy(report = report, isLoading = false)
            } catch (e: Exception) {
                state = state.copy(isLoading = false, errorMessage = e.message ?: "Failed to load")
            }
        }
    }

    fun updateStatus(reportId: Int, newStatus: Int) {
        state = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val report = state.report ?: return@launch
                // ✅ Only update the status field — keep all original report data intact
                reportRepository.updateReport(report.copy(status = newStatus))
                state = state.copy(
                    report = report.copy(status = newStatus),
                    isLoading = false,
                    showStatusDialog = false,
                    statusUpdated = true
                )
            } catch (e: Exception) {
                state = state.copy(isLoading = false, errorMessage = "Failed to update status")
            }
        }
    }

    fun escalateReport(reportId: Int, reason: String) {
        state = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val report = state.report ?: return@launch
                // ✅ Only update status to 4 (Escalated/Refused) — keep original data intact
                reportRepository.updateReport(report.copy(status = 4))
                state = state.copy(
                    report = report.copy(status = 4),
                    isLoading = false,
                    showEscalateDialog = false,
                    escalateReason = "",
                    statusUpdated = true
                )
            } catch (e: Exception) {
                state = state.copy(isLoading = false, errorMessage = "Failed to escalate")
            }
        }
    }

    fun showStatusDialog() { state = state.copy(showStatusDialog = true) }
    fun hideStatusDialog() { state = state.copy(showStatusDialog = false) }
    fun showEscalateDialog() { state = state.copy(showEscalateDialog = true) }
    fun hideEscalateDialog() { state = state.copy(showEscalateDialog = false, escalateReason = "") }
    fun onEscalateReasonChange(value: String) { state = state.copy(escalateReason = value) }
    fun resetStatusUpdated() { state = state.copy(statusUpdated = false) }
    fun clearError() { state = state.copy(errorMessage = null) }
}
