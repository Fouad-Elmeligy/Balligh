package com.example.ballighandroidapp.features.employee.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.features.employee.homeemployee.view.EmployeeHomeScreen
import com.example.ballighandroidapp.features.employee.tasks.view.EmployeeTasksScreen
import com.example.ballighandroidapp.features.employee.accountemployee.view.EmployeeAccountScreen
import com.example.ballighandroidapp.features.employee.reportdetailsemployee.view.EmployeeReportDetailsScreen
import com.example.ballighandroidapp.ui.theme.Primary

sealed class EmployeeTab(val route: String, val title: Int, val icon: ImageVector) {
    object Home : EmployeeTab("emp_home", R.string.nav_home, Icons.Default.Home)
    object Tasks : EmployeeTab("emp_tasks", R.string.nav_tasks, Icons.Default.ListAlt)
    object Account : EmployeeTab("emp_account", R.string.nav_my_account, Icons.Default.Person)
}

@Composable
fun EmployeeDashboardScreen(
    onLogout: () -> Unit,
    onNotificationsClick: () -> Unit = {}
) {
    val navController = rememberNavController()
    val tabs = listOf(EmployeeTab.Home, EmployeeTab.Tasks, EmployeeTab.Account)

    val selectedPillColor = Color(0xFFD3E3DC)
    val selectedContentColor = Color(0xFF1B4332)
    val unselectedContentColor = Color(0xFF6B6B6B)

    Scaffold(
        containerColor = Color(0xFFF1F4F9),
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 0.5.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(64.dp)
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logodark),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(id = R.string.app_name),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Primary,
                            letterSpacing = (-0.5).sp
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Primary.copy(alpha = 0.08f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        IconButton(onClick = onNotificationsClick) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .navigationBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    tabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) selectedPillColor else Color.Transparent)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (currentDestination?.hierarchy?.any { it.route == tab.route } != true) {
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = if (selected) selectedContentColor else unselectedContentColor
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(id = tab.title),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) selectedContentColor else unselectedContentColor
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = EmployeeTab.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(EmployeeTab.Home.route) {
                EmployeeHomeScreen(
                    onInspectReport = { reportId ->
                        navController.navigate("report_details/$reportId")
                    },
                    onViewAllReports = {
                        navController.navigate(EmployeeTab.Tasks.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(EmployeeTab.Tasks.route) {
                EmployeeTasksScreen(
                    onInspectReport = { reportId ->
                        navController.navigate("report_details/$reportId")
                    }
                )
            }

            composable(
                route = "report_details/{reportId}",
                arguments = listOf(navArgument("reportId") { type = NavType.IntType })
            ) { backStackEntry ->
                val reportId = backStackEntry.arguments?.getInt("reportId") ?: -1
                EmployeeReportDetailsScreen(
                    reportId = reportId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(EmployeeTab.Account.route) {
                EmployeeAccountScreen(
                    onLogout = onLogout
                )
            }
        }
    }
}