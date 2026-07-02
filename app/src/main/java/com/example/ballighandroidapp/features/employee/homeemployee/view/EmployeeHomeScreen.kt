package com.example.ballighandroidapp.features.employee.homeemployee.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.components.CitizenReportCard // ✅ استيراد الكومبوننت الموحد
import com.example.ballighandroidapp.features.employee.homeemployee.viewmodel.EmployeeHomeViewModel
import com.example.ballighandroidapp.ui.theme.Primary

@Composable
fun EmployeeHomeScreen(
    onInspectReport: (Int) -> Unit,
    onViewAllReports: () -> Unit,
    viewModel: EmployeeHomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // Welcome Header
        Text(
            text = stringResource(id = R.string.format_welcome_user, "Ahmed"),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
        Text(
            text = stringResource(R.string.daily_report_overview),
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Stat Cards
        EmployeeStatCard(
            title = stringResource(id = R.string.report_plural),
            count = state.totalReports,
            icon = Icons.Outlined.Assignment,
            iconTint = Primary,
            iconBackground = Primary.copy(alpha = 0.1f),
            containerColor = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        EmployeeStatCard(
            title = stringResource(id = R.string.status_under_review),
            count = state.underReviewReports,
            icon = Icons.Default.Refresh,
            iconTint = Color(0xFFD48A00),
            iconBackground = Color(0xFFFFF9E6),
            containerColor = Color(0xFFFFFDF6) // Light Cream
        )

        Spacer(modifier = Modifier.height(16.dp))

        EmployeeStatCard(
            title = stringResource(id = R.string.status_waiting),
            count = state.waitingReports,
            icon = Icons.Default.History,
            iconTint = Color(0xFF0288D1),
            iconBackground = Color(0xFFE1F5FE),
            containerColor = Color(0xFFF0F8FF)
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Latest Reports Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.report_latest),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Text(
                text = stringResource(id = R.string.action_view_all),
                color = Primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onViewAllReports() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        state.latestReports.forEach { report ->
            CitizenReportCard(
                report = report,
                onClick = { onInspectReport(report.reportID) }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun EmployeeStatCard(
    title: String,
    count: Int,
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    containerColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = iconBackground
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.padding(14.dp),
                    tint = iconTint
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = count.toString(),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }
        }
    }
}
