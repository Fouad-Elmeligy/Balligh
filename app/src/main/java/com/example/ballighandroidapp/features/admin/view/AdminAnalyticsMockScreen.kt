package com.example.ballighandroidapp.features.admin.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ballighandroidapp.ui.theme.Primary
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.ballighandroidapp.R

// ─── Static Mock Data ─────────────────────────────────────────────────────────

private val mockCategoryData = listOf(
    "Lighting" to 320,
    "Road" to 580,
    "Water" to 410,
    "Sanitation" to 290,
    "General" to 390,
    "Other" to 210
)

private val mockDistrictData = listOf(
    Triple("Maadi", 90, Color(0xFF10B981)),
    Triple("Nasr City", 82, Color(0xFF6366F1)),
    Triple("Haram", 65, Color(0xFFF59E0B)),
    Triple("Shohra", 88, Color(0xFFEF4444))
)

private val mockCriticalDistricts = listOf(
    Triple("Maadi", "46 late reports", Color(0xFFEF4444)),
    Triple("Nasr City", "26 late reports", Color(0xFFF59E0B)),
    Triple("Dokki", "12 late reports", Color(0xFF10B981))
)

private val mockCriticalLabels = listOf("High", "Medium", "Low")

private val mockWeeklyTrend = listOf(180, 220, 160, 300, 250, 190, 280)
private val mockWeekDays = listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")

// ─── Main Screen ──────────────────────────────────────────────────────────────

@Composable
fun AdminAnalyticsMockScreen() {
    var selectedTab by remember { mutableStateOf(1) } // 0=Day, 1=This Week, 2=This Month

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
                    "Analytics Dashboard",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    "General overview of reports and sectors.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(12.dp))
                // Tab row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Day", "This Week", "This Month").forEachIndexed { index, label ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selectedTab == index) Primary else Color.White,
                            shadowElevation = if (selectedTab == index) 0.dp else 1.dp
                        ) {
                            Text(
                                text = label,
                                color = if (selectedTab == index) Color.White else Color.Gray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Stats cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MockStatCard(
                        modifier = Modifier.weight(1f),
                        value = "2,450",
                        label = "Total Reports",
                        icon = Icons.Default.Assignment,
                        badge = "+12%",
                        badgePositive = true,
                        iconColor = Primary
                    )
                    MockStatCard(
                        modifier = Modifier.weight(1f),
                        value = "1,820",
                        label = "Resolved",
                        icon = Icons.Default.CheckCircle,
                        badge = "+4%",
                        badgePositive = true,
                        iconColor = Color(0xFF10B981)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MockStatCard(
                        modifier = Modifier.weight(1f),
                        value = "450",
                        label = "Pending",
                        icon = Icons.Default.HourglassBottom,
                        badge = "-3%",
                        badgePositive = false,
                        iconColor = Color(0xFFF59E0B)
                    )
                    MockStatCard(
                        modifier = Modifier.weight(1f),
                        value = "2.4 days",
                        label = "Avg Response Time",
                        icon = Icons.Default.Timer,
                        badge = "Stable",
                        badgePositive = true,
                        iconColor = Color(0xFF6366F1)
                    )
                }
            }
        }

        // Reports by Category chart
        item {
            MockCard(title = "Reports by Category") {
                MockBarChart(data = mockCategoryData)
            }
        }

        // District Performance
        item {
            MockCard(title = "District Performance") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    mockDistrictData.forEach { (name, percent, color) ->
                        MockDistrictRow(name = name, percent = percent, color = color)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF1F4F9)
                    ) {
                        Text(
                            "View All Districts",
                            color = Primary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Violations Heatmap
        item {
            MockCard(title = "Violations Heatmap") {
                MockHeatmap()
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    listOf(
                        Color(0xFF10B981) to "High density",
                        Color(0xFF6366F1) to "Medium density",
                        Color(0xFFF1F4F9) to "Low density"
                    ).forEach { (color, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Text(label, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// ─── Sub-components ───────────────────────────────────────────────────────────

@Composable
fun MockCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF0F172A)
                )
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
            content()
        }
    }
}

@Composable
fun MockStatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    badge: String,
    badgePositive: Boolean,
    iconColor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = iconColor.copy(alpha = 0.1f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (badgePositive) Color(0xFF10B981).copy(alpha = 0.12f)
                    else Color(0xFFEF4444).copy(alpha = 0.12f)
                ) {
                    Text(
                        badge,
                        color = if (badgePositive) Color(0xFF10B981) else Color(0xFFEF4444),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                value,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A)
            )
            Text(label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun MockBarChart(data: List<Pair<String, Int>>) {
    val maxValue = data.maxOf { it.second }.toFloat()

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEach { (label, value) ->
                val heightFraction = value / maxValue
                val animatedHeight by animateFloatAsState(
                    targetValue = heightFraction,
                    animationSpec = tween(durationMillis = 800),
                    label = "bar_$label"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 3.dp)
                        .fillMaxHeight(animatedHeight)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Primary, Primary.copy(alpha = 0.4f))
                            )
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            data.forEach { (label, _) ->
                Text(
                    text = label,
                    fontSize = 9.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun MockDistrictRow(name: String, percent: Int, color: Color) {
    val animatedProgress by animateFloatAsState(
        targetValue = percent / 100f,
        animationSpec = tween(durationMillis = 900),
        label = "district_$name"
    )
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(name, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = color.copy(alpha = 0.12f)
            ) {
                Text(
                    "$percent% Received",
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun MockHeatmap() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        // Map background image
        AsyncImage(
            model = R.drawable.map_bg,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F172A).copy(alpha = 0.4f))
        )

        // Heatmap dots drawn on top
        Canvas(modifier = Modifier.fillMaxSize()) {
            val points = listOf(
                Triple(0.5f, 0.5f, 0.08f) to Color(0xFF00BCD4),
                Triple(0.3f, 0.6f, 0.06f) to Color(0xFFF59E0B),
                Triple(0.7f, 0.3f, 0.06f) to Color(0xFFF59E0B),
                Triple(0.2f, 0.3f, 0.05f) to Color(0xFFF59E0B),
            )

            points.forEach { (pos, color) ->
                val (xFrac, yFrac, radiusFrac) = pos
                val radius = size.minDimension * radiusFrac
                val center = Offset(size.width * xFrac, size.height * yFrac)

                drawCircle(color = color.copy(alpha = 0.12f), radius = radius * 2.5f, center = center)
                drawCircle(color = color.copy(alpha = 0.25f), radius = radius * 1.8f, center = center)
                drawCircle(color = color.copy(alpha = 0.5f), radius = radius * 1.2f, center = center)
                drawCircle(color = color.copy(alpha = 0.85f), radius = radius, center = center)
            }
        }
    }
}