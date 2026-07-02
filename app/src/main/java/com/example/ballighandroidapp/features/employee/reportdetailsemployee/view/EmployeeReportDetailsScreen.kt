package com.example.ballighandroidapp.features.employee.reportdetailsemployee.view

import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.features.employee.reportdetailsemployee.viewmodel.EmployeeReportDetailsViewModel
import com.example.ballighandroidapp.ui.theme.Primary
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeReportDetailsScreen(
    reportId: Int,
    onBack: () -> Unit,
    viewModel: EmployeeReportDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val report = uiState.report

    var selectedStatus by remember { mutableIntStateOf(1) }
    var selectedSeverity by remember { mutableIntStateOf(2) }
    var employeeMessage by remember { mutableStateOf("") }

    // Sync state with incoming report data
    LaunchedEffect(report) {
        report?.let {
            selectedStatus = it.status
            selectedSeverity = it.severity
        }
    }

    // Navigate back on success
    LaunchedEffect(uiState.updateSuccess) {
        if (uiState.updateSuccess) {
            viewModel.resetUpdateSuccess()
            onBack()
        }
    }

    Scaffold(
        containerColor = Color(0xFFF1F4F9),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Review Report #BAL-${report?.reportID ?: reportId}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color(0xFF1E293B)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF1F4F9))
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
        } else if (report != null) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ── 1. Image Card ───────────────────────────
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    AsyncImage(
                        model = report.photoUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // ── 2. Citizen Information ───────────────────────────
                SectionLabel(text = "Citizen Details")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ReadOnlyInfoRow(icon = Icons.Default.Person, label = "Full Name", value = uiState.citizenName)
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        ReadOnlyInfoRow(icon = Icons.Default.Phone, label = "Phone Number", value = uiState.citizenPhone)
                    }
                }

                // ── 3. Report Information ───────────────────────────
                SectionLabel(text = "Report Information")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        ReadOnlyInfoRow(icon = Icons.Default.Title, label = "Title", value = report.title)
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        ReadOnlyInfoRow(icon = Icons.Default.List, label = "Category", value = report.problemType)
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        ReadOnlyInfoRow(
                            icon = Icons.Default.CalendarToday, 
                            label = "Reported Date", 
                            value = formatTimestamp(report.dateReported)
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        ReadOnlyInfoRow(icon = Icons.Default.LocationOn, label = "Location", value = report.location ?: report.district)
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        ReadOnlyInfoRow(icon = Icons.Default.Description, label = "Description", value = report.content)
                    }
                }

                // ── 4. Update Severity ───────────────────────────
                SectionLabel(text = "Adjust Severity Level")
                SeverityChoiceChips(
                    selectedSeverity = selectedSeverity,
                    onSeveritySelected = { selectedSeverity = it }
                )

                // ── 5. Update Status ───────────────────────────
                SectionLabel(text = "Change Report Status")
                StatusChoiceChips(
                    selectedStatus = selectedStatus,
                    onStatusSelected = { selectedStatus = it }
                )

                // ── 6. Action Message ───────────────────────────
                SectionLabel(text = "Internal Note / Notification Message")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Message,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.padding(top = 12.dp).size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedTextField(
                            value = employeeMessage,
                            onValueChange = { employeeMessage = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Write a message to the citizen explaining your decision...", color = Color(0xFFCBD5E1), fontSize = 14.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            maxLines = 4,
                            minLines = 3
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ── 7. Submit Button ─────────────────────────────
                Button(
                    onClick = {
                        viewModel.submitEmployeeDecision(selectedStatus, selectedSeverity, employeeMessage)
                    },
                    enabled = !uiState.isUpdating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    if (uiState.isUpdating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = "Submit Decision",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ─── Helpers ───

private fun formatTimestamp(timestamp: Long): String {
    val cal = Calendar.getInstance(Locale.ENGLISH)
    cal.timeInMillis = timestamp
    return DateFormat.format("dd-MM-yyyy hh:mm a", cal).toString()
}

// ─── Sub-components ────────────────────────────────

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1E293B),
        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
    )
}

@Composable
private fun ReadOnlyInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = Color(0xFF1E293B)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Primary,
            modifier = Modifier.size(20.dp).padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                color = valueColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SeverityChoiceChips(
    selectedSeverity: Int,
    onSeveritySelected: (Int) -> Unit
) {
    val severities = listOf(
        1 to Triple(stringResource(id = R.string.priority_low), Color(0xFF047857), Color(0xFFF0FDF4)),
        2 to Triple(stringResource(id = R.string.priority_medium), Color(0xFFB45309), Color(0xFFFFFBEB)),
        3 to Triple(stringResource(id = R.string.priority_critical), Color(0xFFDC2626), Color(0xFFFEF2F2))
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        severities.forEach { (value, info) ->
            val (label, themeColor, _) = info
            val isSelected = selectedSeverity == value
            
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { onSeveritySelected(value) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) themeColor else Color.White,
                border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
                shadowElevation = if (isSelected) 2.dp else 0.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else Color(0xFF475569)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChoiceChips(
    selectedStatus: Int,
    onStatusSelected: (Int) -> Unit
) {
    val statuses = listOf(
        1 to Triple(stringResource(id = R.string.status_under_review), Color(0xFFB45309), Color(0xFFFFFBEB)),
        2 to Triple(stringResource(id = R.string.status_waiting), Color(0xFF1D4ED8), Color(0xFFEFF6FF)),
        3 to Triple(stringResource(id = R.string.status_completed), Color(0xFF047857), Color(0xFFF0FDF4)),
        4 to Triple(stringResource(id = R.string.status_closed), Color(0xFFB91C1C), Color(0xFFFEF2F2))
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusChipItem(item = statuses[0], isSelected = selectedStatus == 1, modifier = Modifier.weight(1f), onSelect = { onStatusSelected(1) })
            StatusChipItem(item = statuses[1], isSelected = selectedStatus == 2, modifier = Modifier.weight(1f), onSelect = { onStatusSelected(2) })
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusChipItem(item = statuses[2], isSelected = selectedStatus == 3, modifier = Modifier.weight(1f), onSelect = { onStatusSelected(3) })
            StatusChipItem(item = statuses[3], isSelected = selectedStatus == 4, modifier = Modifier.weight(1f), onSelect = { onStatusSelected(4) })
        }
    }
}

@Composable
private fun StatusChipItem(
    item: Pair<Int, Triple<String, Color, Color>>,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit
) {
    val (_, info) = item
    val (label, themeColor, _) = info

    Surface(
        modifier = modifier
            .height(54.dp)
            .clickable { onSelect() },
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) themeColor else Color.White,
        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = if (isSelected) 4.dp else 0.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isSelected) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(themeColor))
                }
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else Color(0xFF475569)
                )
            }
        }
    }
}
