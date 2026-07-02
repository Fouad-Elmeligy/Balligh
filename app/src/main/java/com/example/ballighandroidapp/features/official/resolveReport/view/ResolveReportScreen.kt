package com.example.ballighandroidapp.features.official.resolveReport.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.components.LoadingOverlay
import com.example.ballighandroidapp.features.official.resolveReport.vm.ResolveReportViewModel
import com.example.ballighandroidapp.ui.theme.Primary

private val TextPrimary = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF64748B)
private val TextTertiary = Color(0xFF94A3B8)
private val BorderSubtle = Color(0xFFE2E8F0)
private val PrimaryLight = Color(0xFFE6F4F1)
private val SuccessGreen = Color(0xFF22C55E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResolveReportScreen(
    reportId: Int,
    onBackClick: () -> Unit,
    onResolveSuccess: () -> Unit,
    viewModel: ResolveReportViewModel = hiltViewModel()
) {
    // ✅ EXACT VM API: state is mutableStateOf (not StateFlow)
    val state = viewModel.state

    // ✅ VM field: isSuccess — navigate back on success
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.resetState()
            onResolveSuccess()
        }
    }

    // Gallery picker (no camera permission needed, no ImageUtils dependency)
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.onAfterPhotoSelected(it.toString()) }
    }

    val resolutionTypes = listOf(
        stringResource(id = R.string.full_resolution),
        stringResource(id = R.string.temporary_fix),
        stringResource(id = R.string.referred_another_dept)
    )
    var expandedType by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    // ✅ VM field: errorMessage — show snackbar on error
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resolve #BLG-$reportId", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextPrimary) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White, titleContentColor = TextPrimary)
            )
        },
        containerColor = Color(0xFFF8FAFC),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ✅ VM field: afterPhotoUri
                Text(stringResource(id = R.string.after_photo), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        if (state.afterPhotoUri != null) {
                            AsyncImage(
                                model = state.afterPhotoUri,
                                contentDescription = "After photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize().background(PrimaryLight).clickable { galleryLauncher.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Surface(modifier = Modifier.size(64.dp), shape = CircleShape, color = Primary.copy(alpha = 0.1f)) {
                                        Icon(Icons.Default.PhotoCamera, null, tint = Primary, modifier = Modifier.padding(16.dp))
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(stringResource(id = R.string.tap_to_take_photo), fontSize = 14.sp, color = Primary, fontWeight = FontWeight.SemiBold)
                                    Text(stringResource(id = R.string.or_use_gallery), fontSize = 12.sp, color = TextTertiary)
                                }
                            }
                        }
                    }
                }

                // Gallery button (only shown when no photo selected)
                if (state.afterPhotoUri == null) {
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Primary.copy(alpha = 0.3f))
                    ) {
                        Icon(Icons.Default.PhotoLibrary, null, tint = Primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(id = R.string.choose_from_gallery), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Primary)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // ✅ VM field: resolutionType
                Text(stringResource(id = R.string.resolution_type), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Box {
                    OutlinedTextField(
                        value = state.resolutionType,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth().clickable { expandedType = true },
                        placeholder = { Text(stringResource(id = R.string.select_type), color = TextTertiary) },
                        shape = RoundedCornerShape(16.dp),
                        readOnly = true,
                        enabled = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = TextPrimary,
                            disabledBorderColor = BorderSubtle,
                            disabledPlaceholderColor = TextTertiary
                        ),
                        trailingIcon = { Text("▼", fontSize = 10.sp, color = TextTertiary, modifier = Modifier.padding(end = 12.dp)) }
                    )
                    DropdownMenu(expanded = expandedType, onDismissRequest = { expandedType = false }, modifier = Modifier.fillMaxWidth(0.9f)) {
                        resolutionTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = { viewModel.onResolutionTypeSelected(type); expandedType = false }
                            )
                        }
                    }
                }

                // ✅ VM field: resolutionDetails
                Text(stringResource(id = R.string.resolution_details), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                OutlinedTextField(
                    value = state.resolutionDetails,
                    onValueChange = { viewModel.onResolutionDetailsChange(it) },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    placeholder = { Text(stringResource(id = R.string.describe_what_done), color = TextTertiary) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = BorderSubtle,
                        cursorColor = Primary
                    )
                )

                // ✅ VM fields: cost, timeHours
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.cost,
                        onValueChange = { viewModel.onCostChange(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(stringResource(id = R.string.cost_egp), color = TextTertiary) },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary, unfocusedBorderColor = BorderSubtle, cursorColor = Primary),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = state.timeHours,
                        onValueChange = { viewModel.onTimeHoursChange(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(stringResource(id = R.string.time_hrs), color = TextTertiary) },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary, unfocusedBorderColor = BorderSubtle, cursorColor = Primary),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Spacer(Modifier.height(8.dp))

                // ✅ VM field: officialRating
                Text(stringResource(id = R.string.rate_citizen_quality), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(5) { index ->
                        val starValue = index + 1
                        Icon(
                            imageVector = if (starValue <= state.officialRating) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = null,
                            tint = if (starValue <= state.officialRating) Color(0xFFF59E0B) else Color(0xFFCBD5E1),
                            modifier = Modifier.size(36.dp).clip(CircleShape).clickable { viewModel.onRatingSelected(starValue) }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ✅ VM method: resolveReport(reportId), VM field: isLoading
                Button(
                    onClick = { viewModel.resolveReport(reportId) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    enabled = !state.isLoading
                ) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(id = R.string.confirm_resolution), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // ✅ VM field: isLoading
            LoadingOverlay(isLoading = state.isLoading)
        }
    }
}
