package com.example.ballighandroidapp.features.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.helpers.local.data.entities.UserEntity
import com.example.ballighandroidapp.helpers.local.data.repository.ReportRepository
import com.example.ballighandroidapp.helpers.local.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val reportRepository: ReportRepository
) : ViewModel() {

    // Streams all users for the management screen
    val allUsers: StateFlow<List<UserEntity>> = userRepository.getAllUsers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Streams all reports for administrative review
    val allReports: StateFlow<List<ReportEntity>> = reportRepository.getAllReports()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun activateUser(userId: Int) {
        viewModelScope.launch {
            userRepository.getUserById(userId)?.let {
                userRepository.updateUser(it.copy(accountStatus = 1)) // 1: Active
            }
        }
    }

    fun blockUser(userId: Int) {
        viewModelScope.launch {
            userRepository.getUserById(userId)?.let {
                userRepository.updateUser(it.copy(accountStatus = 2)) // 2: Blocked
            }
        }
    }

    fun updateReportStatus(reportId: Int, status: Int) {
        viewModelScope.launch {
            reportRepository.getReportById(reportId)?.let {
                reportRepository.updateReport(it.copy(status = status))
            }
        }
    }
}
