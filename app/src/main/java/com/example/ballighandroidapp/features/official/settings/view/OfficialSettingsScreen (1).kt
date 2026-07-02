package com.example.ballighandroidapp.features.official.settings.view

import android.annotation.SuppressLint
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.features.official.settings.viewmodel.OfficialSettingsViewModel
import com.example.ballighandroidapp.ui.theme.Primary

private val TextPrimary = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF64748B)
private val BorderSubtle = Color(0xFFE2E8F0)
private val PrimaryLight = Color(0xFFE6F4F1)
private val DividerColor = Color(0xFFF1F5F9)
private val ErrorRed = Color(0xFFBA1A1A)
private val ErrorLightBg = Color(0xFFFEF2F2)

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialSettingsScreen(
    onEditProfile: () -> Unit,
    onLogout: () -> Unit,
    onBackClick: () -> Unit = {},
    viewModel: OfficialSettingsViewModel = hiltViewModel()
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val comingSoonMessage = stringResource(id = R.string.feature_coming_soon)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.nav_settings), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // Profile Header Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier.size(96.dp),
                        shape = CircleShape,
                        color = PrimaryLight,
                        border = BorderStroke(2.dp, Primary)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, null, tint = Primary, modifier = Modifier.size(48.dp))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(user?.fullName ?: "Official User", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(id = R.string.official_account), fontSize = 13.sp, color = Primary, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onEditProfile,
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(id = R.string.user_edit_profile), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Section header
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(4.dp, 16.dp).clip(RoundedCornerShape(2.dp)).background(Primary))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(id = R.string.preferences), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
            }
            Spacer(Modifier.height(12.dp))

            // Settings Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    SettingsRow(
                        icon = Icons.Default.Notifications,
                        iconBgColor = PrimaryLight,
                        iconTint = Primary,
                        title = stringResource(id = R.string.settings_notifications),
                        showToggle = true,
                        isToggled = viewModel.isNotificationsEnabled,
                        onToggleChange = {
                            val resId = viewModel.toggleNotifications()
                            Toast.makeText(context, context.getString(resId), Toast.LENGTH_SHORT).show()
                        },
                        onClick = {
                            val resId = viewModel.toggleNotifications()
                            Toast.makeText(context, context.getString(resId), Toast.LENGTH_SHORT).show()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = DividerColor)
                    SettingsRow(
                        icon = Icons.Default.Language,
                        iconBgColor = Color(0xFFEFF6FF),
                        iconTint = Color(0xFF1D4ED8),
                        title = stringResource(id = R.string.settings_app_language),
                        onClick = { Toast.makeText(context, comingSoonMessage, Toast.LENGTH_SHORT).show() }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = DividerColor)
                    SettingsRow(
                        icon = Icons.Default.HelpOutline,
                        iconBgColor = Color(0xFFFFFBEB),
                        iconTint = Color(0xFFB45309),
                        title = stringResource(id = R.string.settings_help_support),
                        onClick = { Toast.makeText(context, comingSoonMessage, Toast.LENGTH_SHORT).show() }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = DividerColor)
                    SettingsRow(
                        icon = Icons.Default.PrivacyTip,
                        iconBgColor = Color(0xFFF3E5F5),
                        iconTint = Color(0xFF8E24AA),
                        title = stringResource(id = R.string.settings_privacy_policy),
                        onClick = { Toast.makeText(context, comingSoonMessage, Toast.LENGTH_SHORT).show() }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Logout
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = ErrorLightBg, contentColor = ErrorRed),
                border = BorderStroke(1.5.dp, ErrorRed.copy(alpha = 0.3f))
            ) {
                Icon(Icons.Default.Logout, null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(stringResource(id = R.string.action_logout), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ErrorRed)
            }
            Spacer(Modifier.height(24.dp))
            Text("Balligh v1.0.0", fontSize = 12.sp, color = TextSecondary.copy(alpha = 0.6f))
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    title: String,
    showToggle: Boolean = false,
    isToggled: Boolean = false,
    onToggleChange: (Boolean) -> Unit = {},
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(modifier = Modifier.size(40.dp), shape = RoundedCornerShape(12.dp), color = iconBgColor) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.padding(8.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(title, modifier = Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        if (showToggle) {
            Switch(
                checked = isToggled,
                onCheckedChange = onToggleChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Primary,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFCBD5E1)
                )
            )
        } else {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextSecondary.copy(alpha = 0.5f))
        }
    }
}
