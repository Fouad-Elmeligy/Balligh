package com.example.ballighandroidapp.helpers.repository.AdminRepository

import com.example.ballighandroidapp.helpers.local.data.entities.UserEntity
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import kotlinx.coroutines.flow.Flow

interface AdminRepository {

    fun getAllUsers(): Flow<List<UserEntity>>

    fun getAllReports(): Flow<List<ReportEntity>>

    suspend fun activateUser(id: Int)

    suspend fun blockUser(id: Int)

    suspend fun updateReportStatus(reportId: Int, status: Int)}