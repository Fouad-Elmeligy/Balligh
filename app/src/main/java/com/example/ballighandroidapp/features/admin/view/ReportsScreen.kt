package com.example.ballighandroidapp.features.admin.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.features.admin.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: AdminViewModel,
    onBackClick: () -> Unit
) {
    // جلب داتا البلاغات الحية والمباشرة من قاعدة البيانات عن طريق الـ Flow
    val reports by viewModel.allReports.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إدارة جميع البلاغات الحية", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (reports.isEmpty()) {
                Text("لا توجد بلاغات مسجلة في قاعدة البيانات حالياً.", modifier = Modifier.align(Alignment.Center), color = Color.Gray)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(reports) { report ->
                        ReportItemCard(
                            report = report,
                            onResolveClick = {
                                // تحديث الحالة إلى 2 (تم الحل) بناءً على الـ Dao logic بتاعك
                                viewModel.updateReportStatus(report.reportID, 2)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReportItemCard(report: ReportEntity, onResolveClick: () -> Unit) {
    // فرضية: status = 1 يعني قيد المراجعة، status = 2 يعني تم الحل
    val isPending = report.status == 1
    val statusColor = if (isPending) Color(0xFFFFA500) else Color(0xFF4CAF50)
    val statusText = if (isPending) "قيد المراجعة" else "تم الحل"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "كود بلاغ: #${report.reportID}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(statusColor.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(text = statusText, color = statusColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = report.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "التفاصيل: ${report.content}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            Text(text = "المنطقة: ${report.district}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

            if (isPending) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onResolveClick) {
                        Text("اعتماد حل البلاغ", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}