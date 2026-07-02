package com.example.ballighandroidapp.features.employee.reportdetailsemployee.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.helpers.local.data.entities.NotificationEntity
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.helpers.local.data.repository.NotificationRepository
import com.example.ballighandroidapp.helpers.local.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmployeeReportDetailsUiState(
    val report: ReportEntity? = null,
    val citizenName: String = "",
    val citizenPhone: String = "",
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val updateSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class EmployeeReportDetailsViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val notificationRepository: NotificationRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val reportId: Int = checkNotNull(savedStateHandle["reportId"])

    private val _uiState = MutableStateFlow(EmployeeReportDetailsUiState())
    val uiState: StateFlow<EmployeeReportDetailsUiState> = _uiState.asStateFlow()

    init {
        loadReport()
    }

    private fun loadReport() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val report = reportRepository.getReportById(reportId)
            if (report != null) {
                // Fetch citizen details using the new repository method
                val citizen = reportRepository.getUserById(report.userID)
                _uiState.update { 
                    it.copy(
                        report = report, 
                        citizenName = citizen?.fullName ?: "Unknown",
                        citizenPhone = citizen?.phone ?: "N/A",
                        isLoading = false 
                    ) 
                }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Report not found") }
            }
        }
    }

    fun submitEmployeeDecision(newStatus: Int, newSeverity: Int, message: String) {
        val currentReport = _uiState.value.report ?: return

        _uiState.update { it.copy(isUpdating = true) }
        viewModelScope.launch {
            try {
                // 1. Update the report in the database
                val updatedReport = currentReport.copy(
                    status = newStatus,
                    severity = newSeverity
                )
                reportRepository.updateReport(updatedReport)

                // 2. Automatically generate and send a notification to the citizen
                val notificationMessage = getNotificationMessage(newStatus, currentReport.title)
                val notification = NotificationEntity(
                    userID = currentReport.userID,
                    message = notificationMessage,
                    isRead = false // Assuming Boolean as per entity definition
                )
                notificationRepository.insertNotification(notification)
                
                // Update UI state to reflect success
                _uiState.update { it.copy(report = updatedReport, isUpdating = false, updateSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isUpdating = false, errorMessage = e.message) }
            }
        }
    }

    /**
     * Generates a localized notification message based on the report status.
     */
    private fun getNotificationMessage(status: Int, reportTitle: String): String {
        val titlePrefix = context.getString(R.string.report_status) + ": "
        val messageBody = when (status) {
            1 -> context.getString(R.string.status_message_under_review, reportTitle)
            2 -> context.getString(R.string.status_message_waiting, reportTitle)
            3 -> context.getString(R.string.status_message_completed, reportTitle)
            4 -> context.getString(R.string.status_message_closed, reportTitle)
            else -> context.getString(R.string.status_received)
        }
        return titlePrefix + messageBody
    }

    fun resetUpdateSuccess() {
        _uiState.update { it.copy(updateSuccess = false) }
    }
}
