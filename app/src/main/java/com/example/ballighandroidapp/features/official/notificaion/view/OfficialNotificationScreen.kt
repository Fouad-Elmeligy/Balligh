package com.example.ballighandroidapp.features.official.notifications.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.features.official.notificaion.vm.OfficialNotificationViewModel
import com.example.ballighandroidapp.helpers.local.data.entities.NotificationEntity
import com.example.ballighandroidapp.ui.theme.Primary

private val TextPrimary = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF64748B)
private val BorderSubtle = Color(0xFFE2E8F0)
private val PrimaryLight = Color(0xFFE6F4F1)
private val UnreadBg = Color(0xFFFAFAFA)
private val NotifGreenBg = Color(0xFFE8F5E9)
private val NotifGreen = Color(0xFF22C55E)
private val NotifRedBg = Color(0xFFFFEBEE)
private val NotifRed = Color(0xFFEF4444)
private val NotifYellowBg = Color(0xFFFFF8E1)
private val NotifYellow = Color(0xFFFFC107)
private val NotifBlueBg = Color(0xFFE3F2FD)
private val NotifBlue = Color(0xFF1976D2)
private val NotifPurpleBg = Color(0xFFF3E5F5)
private val NotifPurple = Color(0xFF9C27B0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialNotificationScreen(
    onBack: () -> Unit,
    viewModel: OfficialNotificationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.nav_notifications), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextPrimary) } },
                actions = {
                    if (state.notifications.any { it.isRead  }) {
                        TextButton(onClick = { viewModel.markAllAsRead() }) {
                            Text(stringResource(id = R.string.mark_all_read), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Primary) }
                }
                state.notifications.isEmpty() -> { EmptyState() }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            NotificationSummary(
                                total = state.notifications.size,
                                unread = state.notifications.count { it.isRead  }
                            )
                        }
                        items(state.notifications) { notification ->
                            NotificationCard(notification, onClick = { viewModel.markAsRead(notification.notifId) })
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationSummary(total: Int, unread: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Primary,
        shadowElevation = 4.dp
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                Icon(Icons.Default.Notifications, null, tint = Color.White, modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(id = R.string.unread_notifications, unread), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(id = R.string.total_notifications, total), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }
            if (unread > 0) {
                Surface(shape = CircleShape, color = Color.White) {
                    Text(unread.toString(), color = Primary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(notification: NotificationEntity, onClick: () -> Unit) {
    val isUnread = notification.isRead
    val (icon, iconBg, iconTint) = classifyNotification(notification.message)

    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isUnread) UnreadBg else Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = iconBg) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.padding(10.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(notificationTitle(notification.message), fontSize = 15.sp, fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold, color = TextPrimary, maxLines = 1)
                Spacer(Modifier.height(2.dp))
                Text(notification.message, fontSize = 13.sp, color = TextSecondary, maxLines = 2, lineHeight = 18.sp)
                Spacer(Modifier.height(6.dp))
                Text(timeAgo(notification.timeDelivered), fontSize = 11.sp, color = TextSecondary.copy(alpha = 0.7f), fontStyle = FontStyle.Italic)
            }
            if (isUnread) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(8.dp).clip(CircleShape).background(Primary))
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Surface(modifier = Modifier.size(96.dp), shape = CircleShape, color = PrimaryLight) {
            Icon(Icons.Default.NotificationsNone, "No notifications", tint = Primary.copy(alpha = 0.5f), modifier = Modifier.padding(24.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(stringResource(id = R.string.all_caught_up_notifications), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(id = R.string.no_notifications_now), fontSize = 14.sp, color = TextSecondary, textAlign = TextAlign.Center, lineHeight = 20.sp)
    }
}

private data class IconStyle(val icon: ImageVector, val bg: Color, val tint: Color)

private fun classifyNotification(message: String): IconStyle {
    val lower = message.lowercase()
    return when {
        lower.contains("assigned") || lower.contains("new report") -> IconStyle(Icons.Default.Assignment, NotifGreenBg, NotifGreen)
        lower.contains("deadline") || lower.contains("urgent") || lower.contains("overdue") -> IconStyle(Icons.Default.Schedule, NotifRedBg, NotifRed)
        lower.contains("resolved") || lower.contains("completed") || lower.contains("solved") -> IconStyle(Icons.Default.CheckCircle, NotifGreenBg, NotifGreen)
        lower.contains("support") || lower.contains("message") -> IconStyle(Icons.AutoMirrored.Filled.Chat, NotifYellowBg, NotifYellow)
        lower.contains("system") || lower.contains("update") -> IconStyle(Icons.Default.Refresh, NotifBlueBg, NotifBlue)
        lower.contains("warning") || lower.contains("alert") -> IconStyle(Icons.Default.Warning, NotifRedBg, NotifRed)
        else -> IconStyle(Icons.Default.Info, NotifPurpleBg, NotifPurple)
    }
}

private fun notificationTitle(message: String): String {
    val lower = message.lowercase()
    return when {
        lower.contains("assigned") -> "New Report Assigned"
        lower.contains("deadline") -> "Deadline Approaching"
        lower.contains("resolved") || lower.contains("solved") -> "Report Resolved"
        lower.contains("support") -> "Support Message"
        lower.contains("system") -> "System Update"
        lower.contains("warning") -> "Warning Alert"
        else -> "Notification"
    }
}

private fun timeAgo(timestamp: Long): String {
    val minutes = (System.currentTimeMillis() - timestamp) / (1000 * 60)
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "$minutes mins ago"
        minutes < 1440 -> "${minutes / 60} hours ago"
        minutes < 43200 -> "${minutes / 1440} days ago"
        else -> { val sdf = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault()); sdf.format(java.util.Date(timestamp)) }
    }
}
