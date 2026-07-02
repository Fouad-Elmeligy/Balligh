package com.example.ballighandroidapp.helpers.repository.AdminRepository

import com.example.ballighandroidapp.helpers.local.data.dao.UserDao
import com.example.ballighandroidapp.helpers.local.data.dao.ReportDao
import javax.inject.Inject

class AdminRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val reportDao: ReportDao
) : AdminRepository {

    override fun getAllUsers() = userDao.getAllUsers()

    override fun getAllReports() = reportDao.getAllReports()

    override suspend fun activateUser(id: Int) {
        userDao.updateStatus(id, 1) // 1 = Active
    }

    override suspend fun blockUser(id: Int) {
        userDao.updateStatus(id, 2) // 2 = Blocked
    }

    override suspend fun updateReportStatus(reportId: Int, status: Int) {
        reportDao.updateStatus(reportId, status)
    }
}