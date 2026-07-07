package com.example.ballighandroidapp.features.employee.homeemployee.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.helpers.local.AppPreferences
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.helpers.local.data.repository.ReportRepository
import com.example.ballighandroidapp.helpers.local.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmployeeHomeUiState(
    val userName: String = "",
    val totalReports: Int = 0,
    val underReviewReports: Int = 0,
    val waitingReports: Int = 0,
    val latestReports: List<ReportEntity> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class EmployeeHomeViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val userRepository: UserRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmployeeHomeUiState())
    val uiState: StateFlow<EmployeeHomeUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            val nationalId = appPreferences.loggedInNationalId ?: return@launch
            
            combine(
                userRepository.getUserByNationalID(nationalId),
                reportRepository.getAllReports()
            ) { user, reports ->
                EmployeeHomeUiState(
                    userName = user?.fullName ?: "",
                    totalReports = reports.size,
                    underReviewReports = reports.count { it.status == 1 },
                    waitingReports = reports.count { it.status == 2 },
                    latestReports = reports.take(5),
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}
