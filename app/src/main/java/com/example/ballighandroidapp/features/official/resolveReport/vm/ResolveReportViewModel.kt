package com.example.ballighandroidapp.features.official.resolveReport.vm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.helpers.local.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResolveReportUiState(
    val afterPhotoUri: String? = null,
    val resolutionDetails: String = "",
    val resolutionType: String = "",
    val cost: String = "",
    val timeHours: String = "",
    val officialRating: Int = 0,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ResolveReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    var state by mutableStateOf(ResolveReportUiState())
        private set

    fun onAfterPhotoSelected(uri: String) { state = state.copy(afterPhotoUri = uri, errorMessage = null) }
    fun onResolutionDetailsChange(value: String) { state = state.copy(resolutionDetails = value) }
    fun onResolutionTypeSelected(value: String) { state = state.copy(resolutionType = value) }
    fun onCostChange(value: String) { state = state.copy(cost = value) }
    fun onTimeHoursChange(value: String) { state = state.copy(timeHours = value) }
    fun onRatingSelected(rating: Int) { state = state.copy(officialRating = rating) }

    fun resolveReport(reportId: Int) {
        val current = state
        if (current.afterPhotoUri == null) {
            state = state.copy(errorMessage = "Please upload an after photo"); return
        }
        if (current.resolutionDetails.isBlank()) {
            state = state.copy(errorMessage = "Please enter resolution details"); return
        }
        if (current.resolutionType.isBlank()) {
            state = state.copy(errorMessage = "Please select resolution type"); return
        }

        state = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val report = reportRepository.getReportById(reportId) ?: run {
                    state = state.copy(isLoading = false, errorMessage = "Report not found")
                    return@launch
                }
                // ✅ Only update status to 3 (Solved) — keep ALL original report data intact
                // (photoUrl stays as the original citizen photo, content stays as original description)
                // Resolution data (afterPhoto, details, cost, etc.) is collected in the UI state
                // but NOT stored in ReportEntity since it doesn't have dedicated fields for them.
                reportRepository.updateReport(report.copy(status = 3))
                state = state.copy(isLoading = false, isSuccess = true)
            } catch (e: Exception) {
                state = state.copy(isLoading = false, errorMessage = e.message ?: "Failed to resolve")
            }
        }
    }

    fun resetState() { state = ResolveReportUiState() }
}
