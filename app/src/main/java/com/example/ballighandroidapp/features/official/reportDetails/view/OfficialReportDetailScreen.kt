package com.example.ballighandroidapp.features.official.reportDetails.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.components.LoadingOverlay
import com.example.ballighandroidapp.features.official.reportDetails.vm.OfficialReportDetailViewModel
import com.example.ballighandroidapp.ui.theme.Primary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TextPrimary = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF64748B)
private val TextTertiary = Color(0xFF94A3B8)
private val BorderSubtle = Color(0xFFE2E8F0)
private val PrimaryLight = Color(0xFFE6F4F1)
private val DividerColor = Color(0xFFF1F5F9)
private val UrgentRed = Color(0xFFEF4444)
private val UrgentRedBg = Color(0xFFFEF2F2)
private val SuccessGreen = Color(0xFF22C55E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialReportDetailScreen(
    reportId: Int,
    onBackClick: () -> Unit,
    onResolveClick: (Int) -> Unit,
    viewModel: OfficialReportDetailViewModel = hiltViewModel()
) {
    // ✅ EXACT VM API: state is mutableStateOf (not StateFlow)
    val state = viewModel.state

    LaunchedEffect(reportId) { viewModel.loadReport(reportId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("#BLG-$reportId", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextPrimary) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextPrimary) } },
                actions = { IconButton(onClick = { viewModel.loadReport(reportId) }) { Icon(Icons.Default.Refresh, "Refresh", tint = Primary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White, titleContentColor = TextPrimary)
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                // ✅ Loading state (no report yet)
                state.isLoading && state.report == null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary)
                    }
                }
                // ✅ Error state (no report + error message)
                state.report == null && state.errorMessage != null -> {
                    Column(
                        Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.ErrorOutline, null, tint = UrgentRed, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(16.dp))
                        Text(state.errorMessage, color = UrgentRed, fontSize = 16.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        OutlinedButton(onClick = { viewModel.loadReport(reportId) }) {
                            Text(stringResource(id = R.string.action_update))
                        }
                    }
                }
                // ✅ Report loaded successfully
                state.report != null -> {
                    val report = state.report!!
                    Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
                        // Hero section
                        Surface(modifier = Modifier.fillMaxWidth().height(200.dp), color = Primary.copy(alpha = 0.05f)) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Center icon
                                Surface(modifier = Modifier.align(Alignment.Center).size(72.dp), shape = CircleShape, color = Primary.copy(alpha = 0.1f)) {
                                    Icon(Icons.Default.Assignment, null, tint = Primary, modifier = Modifier.padding(20.dp))
                                }
                                // Priority badge (top-left) — ReportEntity.severity: 1=Low, 2=Medium, 3=Critical
                                val priorityColor = when (report.severity) {
                                    1 -> SuccessGreen
                                    2 -> Color(0xFFF59E0B)
                                    3 -> UrgentRed
                                    else -> Color.Gray
                                }
                                Surface(
                                    modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = priorityColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = when (report.severity) {
                                            1 -> "Low Priority"
                                            2 -> "Medium Priority"
                                            3 -> "Critical Priority"
                                            else -> "Unknown"
                                        },
                                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = priorityColor,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                // Status badge (top-right) — ReportEntity.status: 1=UnderReview, 2=Waiting, 3=Solved, 4=Refused
                                Surface(
                                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = statusBgColor(report.status)
                                ) {
                                    Text(
                                        text = statusLabel(report.status),
                                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = statusTextColor(report.status),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Column(Modifier.padding(24.dp)) {
                            // Title & Type — ReportEntity.title, problemType, responsibleDepartment
                            Text(report.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = 30.sp)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(shape = RoundedCornerShape(12.dp), color = Primary.copy(alpha = 0.08f)) {
                                    Text(report.problemType, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Primary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                                if (report.responsibleDepartment.isNotEmpty()) {
                                    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFF1F5F9)) {
                                        Text(report.responsibleDepartment, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                    }
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            // Citizen Info Card — ReportEntity.userID
                            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, BorderSubtle)) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = Primary.copy(alpha = 0.1f)) {
                                        Icon(Icons.Default.Person, null, tint = Primary, modifier = Modifier.padding(12.dp))
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(stringResource(id = R.string.user_reporter_info), fontSize = 12.sp, color = TextTertiary, fontWeight = FontWeight.Medium)
                                        Text(stringResource(id = R.string.citizen_n, report.userID), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    }
                                    Surface(shape = RoundedCornerShape(12.dp), color = Primary.copy(alpha = 0.08f)) {
                                        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Phone, null, tint = Primary, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(stringResource(id = R.string.call), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Primary)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            // Info Card — ReportEntity.location, district, dateReported
                            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, BorderSubtle)) {
                                Column(Modifier.padding(16.dp)) {
                                    InfoRow(Icons.Default.LocationOn, stringResource(id = R.string.address), report.location ?: report.district)
                                    HorizontalDivider(Modifier.padding(vertical = 12.dp), color = DividerColor)
                                    InfoRow(Icons.Default.Business, stringResource(id = R.string.district), report.district)
                                    HorizontalDivider(Modifier.padding(vertical = 12.dp), color = DividerColor)
                                    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
                                    InfoRow(Icons.Default.Schedule, stringResource(id = R.string.reported), dateFormatter.format(Date(report.dateReported)))
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            // Description — ReportEntity.content
                            Text(stringResource(id = R.string.report_description), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Spacer(Modifier.height(8.dp))
                            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, BorderSubtle)) {
                                Text(
                                    report.content.ifBlank { "No description provided." },
                                    fontSize = 15.sp, color = Color(0xFF475569), lineHeight = 24.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }

                            Spacer(Modifier.height(24.dp))

                            // Actions
                            Text(stringResource(id = R.string.actions), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Spacer(Modifier.height(12.dp))

                            // ✅ status 1 = Under Review → Start Processing (→ status 2)
                            if (report.status == 1) {
                                PrimaryActionButton(stringResource(id = R.string.start_processing), Icons.Default.PlayArrow, Primary) {
                                    viewModel.updateStatus(reportId, 2)
                                }
                                Spacer(Modifier.height(12.dp))
                            }

                            // ✅ status 2 = Waiting → Resolve Report (navigate to ResolveScreen)
                            if (report.status == 2) {
                                PrimaryActionButton(stringResource(id = R.string.resolve_report), Icons.Default.CheckCircle, SuccessGreen) {
                                    onResolveClick(reportId)
                                }
                                Spacer(Modifier.height(12.dp))
                            }

                            // Update Status (dialog)
                            SecondaryActionButton(stringResource(id = R.string.update_status), Icons.Default.Edit, Primary) {
                                viewModel.showStatusDialog()
                            }
                            Spacer(Modifier.height(12.dp))

                            // Escalate (dialog) — changes status to 4
                            SecondaryActionButton(stringResource(id = R.string.escalate_report), Icons.Default.ArrowUpward, UrgentRed) {
                                viewModel.showEscalateDialog()
                            }

                            Spacer(Modifier.height(32.dp))
                        }
                    }
                }
            }

            // ✅ Status Dialog — VM: showStatusDialog, hideStatusDialog, updateStatus
            if (state.showStatusDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.hideStatusDialog() },
                    title = { Text(stringResource(id = R.string.update_status), fontWeight = FontWeight.Bold) },
                    text = {
                        Column {
                            // ReportEntity.status: 1=UnderReview, 2=Waiting, 3=Solved, 4=Refused
                            StatusOption(stringResource(id = R.string.under_review), 1, state.report?.status, viewModel, reportId)
                            StatusOption(stringResource(id = R.string.in_progress), 2, state.report?.status, viewModel, reportId)
                            StatusOption(stringResource(id = R.string.resolved), 3, state.report?.status, viewModel, reportId)
                        }
                    },
                    confirmButton = {},
                    dismissButton = { TextButton(onClick = { viewModel.hideStatusDialog() }) { Text("Cancel") } }
                )
            }

            // ✅ Escalate Dialog — VM: showEscalateDialog, escalateReason, onEscalateReasonChange, hideEscalateDialog, escalateReport
            if (state.showEscalateDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.hideEscalateDialog() },
                    title = { Text(stringResource(id = R.string.escalate_report), fontWeight = FontWeight.Bold, color = UrgentRed) },
                    text = {
                        Column {
                            Text(stringResource(id = R.string.sure_escalate), fontSize = 14.sp, color = TextSecondary)
                            Spacer(Modifier.height(16.dp))
                            OutlinedTextField(
                                value = state.escalateReason,
                                onValueChange = { viewModel.onEscalateReasonChange(it) },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text(stringResource(id = R.string.reason_escalation), color = TextTertiary) },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = UrgentRed, unfocusedBorderColor = BorderSubtle),
                                minLines = 3
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = { viewModel.escalateReport(reportId, state.escalateReason) },
                            enabled = state.escalateReason.isNotBlank()
                        ) { Text(stringResource(id = R.string.escalate_report), color = UrgentRed, fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = { TextButton(onClick = { viewModel.hideEscalateDialog() }) { Text("Cancel") } }
                )
            }

            // ✅ Success Toast — VM: statusUpdated, resetStatusUpdated
            if (state.statusUpdated) {
                LaunchedEffect(Unit) {
                    delay(2000)
                    viewModel.resetStatusUpdated()
                }
                Surface(modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp), shape = RoundedCornerShape(16.dp), color = SuccessGreen, shadowElevation = 8.dp) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(id = R.string.status_updated_success), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // ✅ Loading overlay (when report is loaded but action is in progress)
            LoadingOverlay(isLoading = state.isLoading && state.report != null)
        }
    }
}

// ─── Sub-components ───────────────────────────────────────────────────────────

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(36.dp), shape = RoundedCornerShape(10.dp), color = Primary.copy(alpha = 0.08f)) {
            Icon(icon, null, tint = Primary, modifier = Modifier.padding(8.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 12.sp, color = TextTertiary, fontWeight = FontWeight.Medium)
            Text(value, fontSize = 15.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PrimaryActionButton(text: String, icon: ImageVector, containerColor: Color, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = containerColor)) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun SecondaryActionButton(text: String, icon: ImageVector, borderColor: Color, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.5.dp, borderColor), colors = ButtonDefaults.outlinedButtonColors(contentColor = borderColor)) {
        Icon(icon, null, tint = borderColor, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = borderColor)
    }
}

@Composable
private fun StatusOption(label: String, statusValue: Int, currentStatus: Int?, viewModel: OfficialReportDetailViewModel, reportId: Int) {
    val isSelected = currentStatus == statusValue
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)),
        color = if (isSelected) PrimaryLight else Color.Transparent
    ) {
        Row(Modifier.padding(12.dp).clip(RoundedCornerShape(12.dp)), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = isSelected, onClick = { viewModel.updateStatus(reportId, statusValue) }, colors = RadioButtonDefaults.colors(selectedColor = Primary))
            Spacer(Modifier.width(8.dp))
            Text(label, fontSize = 15.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal, color = if (isSelected) Primary else TextPrimary)
        }
    }
}

// ─── Helpers ──────────────────────────────────────────────────────────────────
// ReportEntity.status: 1=UnderReview, 2=Waiting, 3=Solved, 4=Refused
private fun statusLabel(status: Int): String = when (status) {
    1 -> "Under Review"
    2 -> "Waiting"
    3 -> "Solved"
    4 -> "Refused"
    else -> "Pending"
}
private fun statusBgColor(status: Int): Color = when (status) {
    1 -> Color(0xFFFFFBEB)
    2 -> Color(0xFFEFF6FF)
    3 -> Color(0xFFF0FDF4)
    4 -> UrgentRedBg
    else -> Color(0xFFF1F5F9)
}
private fun statusTextColor(status: Int): Color = when (status) {
    1 -> Color(0xFFB45309)
    2 -> Color(0xFF1D4ED8)
    3 -> Color(0xFF047857)
    4 -> UrgentRed
    else -> TextSecondary
}
