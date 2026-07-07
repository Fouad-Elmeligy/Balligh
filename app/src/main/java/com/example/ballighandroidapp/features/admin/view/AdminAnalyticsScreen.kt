package com.example.ballighandroidapp.features.admin.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ballighandroidapp.features.admin.viewmodel.AdminAnalyticsViewModel
import com.example.ballighandroidapp.features.admin.viewmodel.AnalyticsUiState
import com.example.ballighandroidapp.features.admin.viewmodel.CategoryStat
import com.example.ballighandroidapp.features.admin.viewmodel.DistrictStat
import com.example.ballighandroidapp.ui.theme.Primary

@Composable
fun AdminAnalyticsScreen(
    viewModel: AdminAnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoadingData) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Primary)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F4F9)),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "لوحة التحليلات",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "نظرة شاملة على البلاغات والأحياء",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiniStatCard(
                    modifier = Modifier.weight(1f),
                    value = uiState.totalReports.toString(),
                    label = "إجمالي البلاغات",
                    icon = Icons.Default.Assignment,
                    color = Primary
                )
                MiniStatCard(
                    modifier = Modifier.weight(1f),
                    value = uiState.resolvedCount.toString(),
                    label = "محلول",
                    icon = Icons.Default.CheckCircle,
                    color = Color(0xFF10B981)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiniStatCard(
                    modifier = Modifier.weight(1f),
                    value = uiState.pendingCount.toString(),
                    label = "قيد المراجعة",
                    icon = Icons.Default.HourglassBottom,
                    color = Color(0xFFF59E0B)
                )
                MiniStatCard(
                    modifier = Modifier.weight(1f),
                    value = "${uiState.completionRate}%",
                    label = "نسبة الإنجاز",
                    icon = Icons.Default.TrendingUp,
                    color = Color(0xFF6366F1)
                )
            }
        }

        // Completion Rate Bar
        item {
            AnalyticsCard(title = "نسبة الإنجاز الكلية") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.completionRate}%",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Primary
                        )
                        Surface(
                            color = if (uiState.completionRate >= 70)
                                Color(0xFF10B981).copy(alpha = 0.15f)
                            else Color(0xFFF59E0B).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (uiState.completionRate >= 70) "ممتاز" else "يحتاج تحسين",
                                color = if (uiState.completionRate >= 70) Color(0xFF10B981) else Color(0xFFF59E0B),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    AnimatedProgressBar(
                        progress = uiState.completionRate / 100f,
                        color = Primary
                    )
                }
            }
        }

        // Reports by Category Chart
        item {
            AnalyticsCard(title = "البلاغات حسب النوع") {
                if (uiState.categoryStats.isEmpty()) {
                    Text("لا توجد بيانات", color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                } else {
                    BarChart(
                        stats = uiState.categoryStats,
                        maxValue = uiState.categoryStats.maxOf { it.count }
                    )
                }
            }
        }

        // District Performance
        item {
            AnalyticsCard(title = "أداء الأحياء") {
                if (uiState.districtStats.isEmpty()) {
                    Text("لا توجد بيانات", color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        uiState.districtStats.take(5).forEach { stat ->
                            DistrictRow(stat = stat, total = uiState.totalReports)
                        }
                    }
                }
            }
        }

        // Critical Districts
        if (uiState.criticalDistricts.isNotEmpty()) {
            item {
                AnalyticsCard(
                    title = "الأحياء الحرجة",
                    titleColor = Color(0xFFEF4444),
                    icon = Icons.Default.Warning
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.criticalDistricts.forEach { stat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFFEF4444).copy(alpha = 0.12f),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.padding(6.dp)
                                        )
                                    }
                                    Column {
                                        Text(stat.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("${stat.count} بلاغ حرج", color = Color.Gray, fontSize = 12.sp)
                                    }
                                }
                                Surface(
                                    color = Color(0xFFEF4444),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "عالي",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Gemini AI Insights
        item {
            GeminiInsightsCard(
                insights = uiState.geminiInsights,
                isLoading = uiState.isLoadingInsights
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// ─── Sub-components ───────────────────────────────────────────────────────────

@Composable
fun AnalyticsCard(
    title: String,
    titleColor: Color = Color(0xFF0F172A),
    icon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                icon?.let {
                    Icon(it, contentDescription = null, tint = titleColor, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = titleColor
                )
            }
            content()
        }
    }
}

@Composable
fun MiniStatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    color: Color
) {
    Surface(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.12f),
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.padding(6.dp)
                )
            }
            Column {
                Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
                Text(label, fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun AnimatedProgressBar(progress: Float, color: Color) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000),
        label = "progress"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(6.dp))
                .background(color)
        )
    }
}

@Composable
fun BarChart(stats: List<CategoryStat>, maxValue: Int) {
    val barColors = listOf(
        Primary, Color(0xFF6366F1), Color(0xFFF59E0B),
        Color(0xFF10B981), Color(0xFFEF4444), Color(0xFF8B5CF6)
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        stats.take(6).forEachIndexed { index, stat ->
            val barColor = barColors[index % barColors.size]
            val progress = if (maxValue > 0) stat.count.toFloat() / maxValue else 0f
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(durationMillis = 800 + index * 100),
                label = "bar_$index"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stat.name,
                    fontSize = 12.sp,
                    color = Color(0xFF334155),
                    modifier = Modifier.width(90.dp),
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(barColor.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .background(barColor),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        if (animatedProgress > 0.15f) {
                            Text(
                                text = stat.count.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DistrictRow(stat: DistrictStat, total: Int) {
    val progress = if (total > 0) stat.count.toFloat() / total else 0f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stat.name, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
            Text("${stat.percentage}% تم استلامه", fontSize = 12.sp, color = Color.Gray)
        }
        AnimatedProgressBar(progress = progress, color = Primary)
    }
}

@Composable
fun GeminiInsightsCard(insights: String, isLoading: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Primary.copy(alpha = 0.06f),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Primary,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(6.dp)
                    )
                }
                Column {
                    Text(
                        "تحليل الذكاء الاصطناعي",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Primary
                    )
                    Text("مدعوم بـ Gemini AI", fontSize = 11.sp, color = Primary.copy(alpha = 0.6f))
                }
            }

            HorizontalDivider(color = Primary.copy(alpha = 0.15f))

            if (isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Primary
                    )
                    Text(
                        "جاري تحليل البيانات...",
                        color = Primary.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                }
            } else if (insights.isNotEmpty()) {
                Text(
                    text = insights,
                    fontSize = 14.sp,
                    color = Color(0xFF1E293B),
                    lineHeight = 22.sp
                )
            } else {
                Text(
                    text = "أضف بيانات كافية لتفعيل التحليل الذكي",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
    }
}
