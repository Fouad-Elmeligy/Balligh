package com.example.ballighandroidapp.features.official.dashboard.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.features.official.dashboard.vm.OfficialDashboardViewModel
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.ui.theme.Primary

private val TextPrimary = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF64748B)
private val BorderSubtle = Color(0xFFE2E8F0)
private val StatusNewDot = Color(0xFFF59E0B)
private val StatusNewBg = Color(0xFFFFFBEB)
private val StatusNewText = Color(0xFFB45309)
private val StatusProgressDot = Color(0xFF3B82F6)
private val StatusProgressBg = Color(0xFFEFF6FF)
private val StatusProgressText = Color(0xFF1D4ED8)
private val StatusResolvedDot = Color(0xFF22C55E)
private val StatusResolvedBg = Color(0xFFF0FDF4)
private val StatusResolvedText = Color(0xFF047857)
private val StatusUrgentDot = Color(0xFFEF4444)

@Composable
fun OfficialDashboardScreen(
    onReportClick: (Int) -> Unit,
    onNotificationsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onTaskListClick: () -> Unit = {},
    viewModel: OfficialDashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {
        // Top App Bar — same style as Citizen (logo + bell + settings)
        Surface(modifier = Modifier.fillMaxWidth(), color = Color.White, shadowElevation = 0.5.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Primary.copy(alpha = 0.08f)) {
                        Icon(Icons.Default.Assignment, null, tint = Primary, modifier = Modifier.padding(10.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(id = R.string.balligh_english), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Primary, letterSpacing = (-0.5).sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BadgedBox(badge = {
                        if (state.totalNew > 0) {
                            Badge(containerColor = StatusUrgentDot, contentColor = Color.White) {
                                Text(state.totalNew.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }) {
                        IconButton(onClick = onNotificationsClick) {
                            Icon(Icons.Default.Notifications, null, tint = Primary, modifier = Modifier.size(24.dp))
                        }
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, null, tint = Primary, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            // Welcome
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)) {
                    Text(stringResource(id = R.string.official_welcome), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = 40.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(id = R.string.official_subtitle), fontSize = 16.sp, color = TextSecondary)
                }
            }

            // Stats — EXACT VM fields: totalNew, totalInProgress, totalResolved
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatCard(state.totalNew.toString(), stringResource(id = R.string.status_new), Icons.Default.Assignment, StatusNewDot, StatusNewBg, Modifier.weight(1f))
                    StatCard(state.totalInProgress.toString(), stringResource(id = R.string.in_progress), Icons.Default.Schedule, StatusProgressDot, StatusProgressBg, Modifier.weight(1f))
                    StatCard(state.totalResolved.toString(), stringResource(id = R.string.resolved), Icons.Default.CheckCircle, StatusResolvedDot, StatusResolvedBg, Modifier.weight(1f))
                }
            }

            // Quick action: View All Tasks
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).clickable { onTaskListClick() },
                    shape = RoundedCornerShape(32.dp), color = Primary, shadowElevation = 8.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Surface(modifier = Modifier.align(Alignment.TopEnd).offset(x = 40.dp, y = (-40).dp).size(150.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.05f)) {}
                        Row(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(modifier = Modifier.size(56.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                                Icon(Icons.Default.ListAlt, null, tint = Color.White, modifier = Modifier.padding(14.dp).size(28.dp))
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(id = R.string.view_all_tasks), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("${state.totalNew + state.totalInProgress} ${stringResource(id = R.string.active_reports_need_attention)}", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }

            // Urgent / New Reports — EXACT VM field: newReports
            if (state.newReports.isNotEmpty()) {
                item { SectionHeader(stringResource(id = R.string.urgent_reports), "${state.totalNew} new", StatusNewDot) }
                items(state.newReports.take(5)) { report ->
                    ReportCard(report, onClick = { onReportClick(report.reportID) }, modifier = Modifier.padding(horizontal = 24.dp))
                }
            }

            // In Progress — EXACT VM field: inProgressReports
            if (state.inProgressReports.isNotEmpty()) {
                item { SectionHeader(stringResource(id = R.string.in_progress_reports), "${state.totalInProgress} active", StatusProgressDot) }
                items(state.inProgressReports.take(3)) { report ->
                    ReportCard(report, onClick = { onReportClick(report.reportID) }, modifier = Modifier.padding(horizontal = 24.dp))
                }
            }

            // Resolved — EXACT VM field: resolvedReports
            if (state.resolvedReports.isNotEmpty()) {
                item { SectionHeader(stringResource(id = R.string.recently_resolved), "${state.totalResolved} done", StatusResolvedDot) }
                items(state.resolvedReports.take(3)) { report ->
                    ReportCard(report, onClick = { onReportClick(report.reportID) }, modifier = Modifier.padding(horizontal = 24.dp))
                }
            }

            // Empty state
            if (state.newReports.isEmpty() && state.inProgressReports.isEmpty() && state.resolvedReports.isEmpty()) {
                item { EmptyState(Modifier.padding(horizontal = 24.dp)) }
            }
        }
    }
}

@Composable
private fun StatCard(count: String, label: String, icon: ImageVector, accentColor: Color, bgColor: Color, modifier: Modifier) {
    Surface(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
        color = Color.White
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = bgColor) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.padding(10.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(count, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
            Text(label, fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String, accentDot: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(accentDot))
            Spacer(Modifier.width(8.dp))
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
        Surface(shape = RoundedCornerShape(12.dp), color = accentDot.copy(alpha = 0.1f)) {
            Text(subtitle, fontSize = 12.sp, color = accentDot, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
        }
    }
}

@Composable
private fun ReportCard(report: ReportEntity, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (badgeBg, badgeText, badgeDot) = when (report.status) {
        1 -> Triple(StatusNewBg, StatusNewText, StatusNewDot)
        2 -> Triple(StatusProgressBg, StatusProgressText, StatusProgressDot)
        3 -> Triple(StatusResolvedBg, StatusResolvedText, StatusResolvedDot)
        else -> Triple(StatusNewBg, StatusNewText, StatusNewDot)
    }
    Card(
        modifier = modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(70.dp), shape = RoundedCornerShape(16.dp), color = badgeDot.copy(alpha = 0.08f)) {
                Icon(Icons.Default.Assignment, null, tint = badgeDot, modifier = Modifier.padding(18.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("#BLG-${report.reportID}", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Surface(color = badgeBg, shape = RoundedCornerShape(12.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(badgeDot))
                            Spacer(Modifier.width(6.dp))
                            Text(statusLabel(report.status), color = badgeText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(report.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary, maxLines = 1)
                Text(report.location ?: report.district, color = TextSecondary, fontSize = 13.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)) {
        Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(modifier = Modifier.size(72.dp), shape = CircleShape, color = Primary.copy(alpha = 0.08f)) {
                Icon(Icons.Default.CheckCircle, null, tint = Primary, modifier = Modifier.padding(20.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(id = R.string.all_caught_up), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(id = R.string.no_reports_attention), fontSize = 14.sp, color = TextSecondary)
        }
    }
}

private fun statusLabel(status: Int): String = when (status) {
    1 -> "Under Review"
    2 -> "Waiting"
    3 -> "Solved"
    else -> "Pending"
}
