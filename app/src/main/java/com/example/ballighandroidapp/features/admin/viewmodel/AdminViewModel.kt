package com.example.ballighandroidapp.features.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.helpers.local.data.entities.UserEntity
import com.example.ballighandroidapp.helpers.repository.AdminRepository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    // تحويل الـ Flow القادم من الـ DB إلى StateFlow ليقرأه الـ Compose علطول
    val allUsers: StateFlow<List<UserEntity>> = adminRepository.getAllUsers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allReports: StateFlow<List<ReportEntity>> = adminRepository.getAllReports()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // إجراءات التحكم في المستخدمين (بناءً على الـ Repos الحقيقية بتاعتك)
    fun activateUser(userId: Int) {
        viewModelScope.launch {
            adminRepository.activateUser(userId)
        }
    }

    fun blockUser(userId: Int) {
        viewModelScope.launch {
            adminRepository.blockUser(userId)
        }
    }

    fun updateReportStatus(reportId: Int, status: Int) {
        viewModelScope.launch {
            adminRepository.updateReportStatus(reportId, status)
        }
    }
}