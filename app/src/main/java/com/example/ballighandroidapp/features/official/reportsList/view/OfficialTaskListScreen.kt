package com.example.ballighandroidapp.features.official.reportsList.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
private val PrimaryLight = Color(0xFFE6F4F1)
private val StatusNewRed = Color(0xFFE63946)
private val StatusNewRedBg = Color(0xFFFFF5F5)
private val StatusProgressYellow = Color(0xFFF9C74F)
private val StatusProgressYellowBg = Color(0xFFFFFBEB)
private val StatusCompletedGreen = Color(0xFF22C55E)
private val StatusCompletedGreenBg = Color(0xFFF0FDF4)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialTaskListScreen(
    onBackClick: () -> Unit,
    onReportClick: (Int) -> Unit,
    viewModel: OfficialDashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableIntStateOf(0) }
    val filters = listOf(
        stringResource(id = R.string.status_all),
        stringResource(id = R.string.status_new),
        stringResource(id = R.string.in_progress),
        stringResource(id = R.string.status_completed)
    )

    val allReports = remember(state) {
        (state.newReports + state.inProgressReports + state.resolvedReports)
    }
    val filteredReports = remember(allReports, selectedFilter, searchQuery) {
        allReports.filter { report ->
            val matchesFilter = when (selectedFilter) {
                1 -> report.status == 1
                2 -> report.status == 2
                3 -> report.status == 3
                else -> true
            }
            val matchesSearch = searchQuery.isBlank() ||
                report.title.contains(searchQuery, ignoreCase = true) ||
                report.district.contains(searchQuery, ignoreCase = true) ||
                report.problemType.contains(searchQuery, ignoreCase = true) ||
                report.reportID.toString().contains(searchQuery)
            matchesFilter && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.task_list), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextPrimary) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                placeholder = { Text(stringResource(id = R.string.search_reports_districts), color = TextSecondary, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = TextSecondary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Close, "Clear", tint = TextSecondary) }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    cursorColor = Primary
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search)
            )

            // Filter chips
            LazyRow(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters.size) { index ->
                    val isSelected = selectedFilter == index
                    val accentColor = when (index) { 1 -> StatusNewRed; 2 -> StatusProgressYellow; 3 -> StatusCompletedGreen; else -> Primary }
                    Surface(
                        modifier = Modifier.clickable { selectedFilter = index },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) accentColor else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) accentColor else BorderSubtle)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(filters[index], fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) Color.White else TextSecondary)
                            Spacer(Modifier.width(4.dp))
                            val count = when (index) { 1 -> state.totalNew; 2 -> state.totalInProgress; 3 -> state.totalResolved; else -> allReports.size }
                            Surface(shape = CircleShape, color = if (isSelected) Color.White.copy(alpha = 0.25f) else accentColor.copy(alpha = 0.1f)) {
                                Text(count.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else accentColor, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(stringResource(id = R.string.tasks_found, filteredReports.size), fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))

            if (filteredReports.isEmpty()) {
                EmptyTasks(Modifier.fillMaxSize().weight(1f))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredReports) { report -> TaskCard(report, onClick = { onReportClick(report.reportID) }) }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun TaskCard(report: ReportEntity, onClick: () -> Unit) {
    val (badgeText, badgeBg, badgeTextCol, accentBar) = when (report.status) {
        1 -> Quad("NEW", StatusNewRedBg, StatusNewRed, StatusNewRed)
        2 -> Quad("PROGRESS", StatusProgressYellowBg, Color(0xFFB45309), StatusProgressYellow)
        3 -> Quad("RESOLVED", StatusCompletedGreenBg, StatusCompletedGreen, StatusCompletedGreen)
        else -> Quad("URGENT", StatusNewRedBg, StatusNewRed, StatusNewRed)
    }
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min).padding(end = 14.dp, top = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).fillMaxHeight().clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)).background(accentBar))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("#BLG-${report.reportID}", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                    Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(badgeTextCol))
                            Spacer(Modifier.width(4.dp))
                            Text(badgeText, fontSize = 9.sp, color = badgeTextCol, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(report.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = TextSecondary, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(report.district.ifBlank { "Unknown" }, fontSize = 12.sp, color = TextSecondary)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.Category, null, tint = TextSecondary, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(report.problemType, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
                }
            }
            Icon(Icons.Default.ChevronRight, null, tint = TextSecondary.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun EmptyTasks(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Surface(modifier = Modifier.size(80.dp), shape = CircleShape, color = PrimaryLight) {
            Icon(Icons.Default.SearchOff, null, tint = Primary.copy(alpha = 0.5f), modifier = Modifier.padding(24.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(id = R.string.no_tasks_found), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.height(4.dp))
        Text(stringResource(id = R.string.adjust_filters), fontSize = 13.sp, color = TextSecondary)
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
