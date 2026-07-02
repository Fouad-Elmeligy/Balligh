package com.example.ballighandroidapp.approot

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.features.auth.RoleSelectionScreen
import com.example.ballighandroidapp.features.auth.login.view.LoginScreen
import com.example.ballighandroidapp.features.auth.register.view.RegisterScreen
import com.example.ballighandroidapp.features.citizen.view.CitizenAccountScreen
import com.example.ballighandroidapp.features.citizen.view.CitizenAddReportScreen
import com.example.ballighandroidapp.features.citizen.view.CitizenEditProfileScreen
import com.example.ballighandroidapp.features.citizen.view.CitizenHomeScreen
import com.example.ballighandroidapp.features.citizen.view.CitizenNotificationScreen
import com.example.ballighandroidapp.features.citizen.view.CitizenReportsScreen
import com.example.ballighandroidapp.features.citizen.viewmodel.CitizenAccountViewModel
import com.example.ballighandroidapp.features.citizen.viewmodel.CitizenMainViewModel
import com.example.ballighandroidapp.features.citizen.viewmodel.NotificationViewModel
import com.example.ballighandroidapp.features.official.dashboard.view.OfficialDashboardScreen
import com.example.ballighandroidapp.features.official.dashboard.vm.OfficialDashboardViewModel
import com.example.ballighandroidapp.features.official.notifications.view.OfficialNotificationScreen
import com.example.ballighandroidapp.features.official.personalInfo.view.PersonalInfoScreen
import com.example.ballighandroidapp.features.official.reportDetails.view.OfficialReportDetailScreen
import com.example.ballighandroidapp.features.official.reportsList.view.OfficialTaskListScreen
import com.example.ballighandroidapp.features.official.resolveReport.view.ResolveReportScreen
import com.example.ballighandroidapp.features.official.settings.view.OfficialSettingsScreen
import com.example.ballighandroidapp.features.onboardingScreens.OnboardingScreen
import com.example.ballighandroidapp.features.splashScreen.SplashScreen
import com.example.ballighandroidapp.helpers.local.AppPreferences
import com.example.ballighandroidapp.ui.theme.Primary

// ═══════════════════════════════════════════════════════════════════════════════
// ROUTES (String-based)
// ═══════════════════════════════════════════════════════════════════════════════

sealed class Screen(val route: String) {
    // ── Auth Flow ────────────────────────────────────────────────────────
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object RoleSelection : Screen("role_selection")
    object Login : Screen("login")
    object Register : Screen("register")

    // ── Citizen Flow ─────────────────────────────────────────────────────
    object Dashboard : Screen("dashboard")
    object EditProfile : Screen("edit_profile")
    object AddReport : Screen("add_report")
    object Notifications : Screen("notifications")

    // ── Official Flow ────────────────────────────────────────────────────
    object OfficialDashboard : Screen("official_dashboard")
    object OfficialReportDetail : Screen("official_report_detail/{reportId}")
    object ResolveReport : Screen("resolve_report/{reportId}")
    object OfficialNotifications : Screen("official_notifications")
    object OfficialSettings : Screen("official_settings")
    object PersonalInfo : Screen("personal_info")
    object OfficialTaskList : Screen("official_task_list")

    companion object {
        fun officialReportDetailRoute(reportId: Int) = "official_report_detail/$reportId"
        fun resolveReportRoute(reportId: Int) = "resolve_report/$reportId"
    }

    // ── Admin Flow ───────────────────────────────────────────────────────
    object AdminDashboard : Screen("admin_dashboard")
    object Heatmap : Screen("heatmap")
    object BudgetPriority : Screen("budget_priority")


}
sealed class OfficialBottomNav(val route: String, val title: String, val icon: ImageVector) {
    object Home : OfficialBottomNav("official_home_tab", "Home", Icons.Default.Home)
    object Tasks : OfficialBottomNav("official_tasks_tab", "Tasks", Icons.Default.Task)
    object Account : OfficialBottomNav("official_account_tab", "Account", Icons.Default.Person)
}

sealed class BottomNavScreen(val route: String, val title: Int, val icon: ImageVector) {
    object Home : BottomNavScreen("home_tab", R.string.nav_home, Icons.Default.Home)
    object Reports :
        BottomNavScreen("reports_tab", R.string.nav_reports, Icons.AutoMirrored.Outlined.Assignment)

    object Account : BottomNavScreen("account_tab", R.string.nav_my_account, Icons.Default.Person)
}

// ═══════════════════════════════════════════════════════════════════════════════
// APP ROOT
// ═══════════════════════════════════════════════════════════════════════════════

@SuppressLint("UnrememberedGetBackStackEntry")
@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val appPreferences = remember { AppPreferences(context) }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // ════════════════════════════════════════════════════════════════════
        // AUTH FLOW
        // ════════════════════════════════════════════════════════════════════

        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToOnboarding = {
                    when {
                        appPreferences.isFirstTimeLaunch -> {
                            navController.navigate(Screen.Onboarding.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }

                        appPreferences.isUserLoggedIn -> {
                            navigateBasedOnRole(
                                navController,
                                appPreferences.loggedInRole,
                                Screen.Splash.route
                            )
                        }

                        else -> {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinish = {
                    appPreferences.isFirstTimeLaunch = false
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onRoleSelected = { roleNumber ->
                    appPreferences.loggedInRole = roleNumber
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.RoleSelection.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    appPreferences.isUserLoggedIn = true
                    navigateBasedOnRole(
                        navController,
                        appPreferences.loggedInRole,
                        Screen.Login.route
                    )
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onForgotPassword = {}
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    appPreferences.isUserLoggedIn = true
                    when (appPreferences.loggedInRole) {
                        1 -> {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Register.route) { inclusive = true }
                            }
                        }

                        2 -> {
                            navController.navigate(Screen.OfficialDashboard.route) {
                                popUpTo(Screen.Register.route) { inclusive = true }
                            }
                        }
                        3 -> {

                        }

                    }

                },
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        // ════════════════════════════════════════════════════════════════════
        // CITIZEN FLOW
        // ════════════════════════════════════════════════════════════════════

        composable(Screen.Dashboard.route) {
            val accountViewModel: CitizenAccountViewModel = hiltViewModel()

            LaunchedEffect(Unit) {
                accountViewModel.prepareEdit()
            }

            CitizenDashboard(
                accountViewModel = accountViewModel,
                onEditProfile = { navController.navigate(Screen.EditProfile.route) },
                onAddReport = { navController.navigate(Screen.AddReport.route) },
                onNotificationsClick = { navController.navigate(Screen.Notifications.route) },
                onLogout = {
                    appPreferences.logout()
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.EditProfile.route) {
            val dashboardEntry =
                remember(navController) { navController.getBackStackEntry(Screen.Dashboard.route) }
            val accountViewModel: CitizenAccountViewModel = hiltViewModel(dashboardEntry)

            CitizenEditProfileScreen(
                viewModel = accountViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AddReport.route) {
            CitizenAddReportScreen(
                onBackClick = { navController.popBackStack() },
                onReportSent = { navController.popBackStack() }
            )
        }

        composable(Screen.Notifications.route) {
            val notificationViewModel: NotificationViewModel = hiltViewModel()
            CitizenNotificationScreen(
                viewModel = notificationViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // ── OFFICIAL ─────────────────────────────────────────────────────
        composable(Screen.OfficialDashboard.route) {
            OfficialDashboardWithBottomNav(
                onReportClick = { reportId -> navController.navigate(Screen.officialReportDetailRoute(reportId)) },
                onNotificationsClick = { navController.navigate(Screen.OfficialNotifications.route) },
                onSettingsClick = { navController.navigate(Screen.OfficialSettings.route) },
                onTaskListClick = { navController.navigate(Screen.OfficialTaskList.route) },
                onLogout = {
                    appPreferences.logout(); navController.navigate(Screen.Login.route) { popUpTo(Screen.OfficialDashboard.route) { inclusive = true } }
                }
            )
        }
        composable(Screen.OfficialReportDetail.route, arguments = listOf(navArgument("reportId") { type = NavType.IntType })) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getInt("reportId") ?: 0
            OfficialReportDetailScreen(
                reportId = reportId,
                onBackClick = { navController.popBackStack() },
                onResolveClick = { id -> navController.navigate(Screen.resolveReportRoute(id)) }
            )
        }
        composable(Screen.ResolveReport.route, arguments = listOf(navArgument("reportId") { type = NavType.IntType })) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getInt("reportId") ?: 0
            ResolveReportScreen(reportId = reportId, onBackClick = { navController.popBackStack() }, onResolveSuccess = { navController.popBackStack() })
        }
        composable(Screen.OfficialNotifications.route) {
            OfficialNotificationScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.OfficialSettings.route) {
            OfficialSettingsScreen(
                onEditProfile = { navController.navigate(Screen.PersonalInfo.route) },
                onLogout = { appPreferences.logout(); navController.navigate(Screen.Login.route) { popUpTo(Screen.OfficialDashboard.route) { inclusive = true } } },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.PersonalInfo.route) {
            PersonalInfoScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.OfficialTaskList.route) {
            OfficialTaskListScreen(
                onBackClick = { navController.popBackStack() },
                onReportClick = { reportId -> navController.navigate(Screen.officialReportDetailRoute(reportId)) }
            )
        }

    }
}
// ═══════════════════════════════════════════════════════════════════════════════
// OFFICIAL DASHBOARD WITH BOTTOM NAV (same style as CitizenDashboard)
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun OfficialDashboardWithBottomNav(
    onReportClick: (Int) -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTaskListClick: () -> Unit,
    onLogout: () -> Unit
) {
    val dashboardNavController = rememberNavController()
    val viewModel: OfficialDashboardViewModel = hiltViewModel()

    val items = listOf(OfficialBottomNav.Home, OfficialBottomNav.Tasks, OfficialBottomNav.Account)

    Scaffold(
        containerColor = Color(0xFFF1F4F9),
        bottomBar = {
            Surface(
                color = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                NavigationBar(
                    containerColor = Color.White,
                    modifier = Modifier.height(80.dp)
                ) {
                    val navBackStackEntry by dashboardNavController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    items.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            icon = {
                                Box(
                                    modifier = Modifier.size(width = 64.dp, height = 32.dp).clip(RoundedCornerShape(16.dp)).background(if (selected) Primary.copy(alpha = 0.15f) else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = screen.icon, contentDescription = null, tint = if (selected) Primary else Color.Gray, modifier = Modifier.size(24.dp))
                                }
                            },
                            label = {
                                Text(text = screen.title, style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) Primary else Color.Gray)
                            },
                            selected = selected,
                            onClick = {
                                dashboardNavController.navigate(screen.route) {
                                    popUpTo(dashboardNavController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(dashboardNavController, startDestination = OfficialBottomNav.Home.route, modifier = Modifier.padding(innerPadding)) {
            composable(OfficialBottomNav.Home.route) {
                OfficialDashboardScreen(
                    onReportClick = onReportClick,
                    onNotificationsClick = onNotificationsClick,
                    onSettingsClick = onSettingsClick,
                    onTaskListClick = onTaskListClick,
                    viewModel = viewModel
                )
            }
            composable(OfficialBottomNav.Tasks.route) {
                OfficialTaskListScreen(
                    onBackClick = { dashboardNavController.navigate(OfficialBottomNav.Home.route) { popUpTo(dashboardNavController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                    onReportClick = onReportClick,
                    viewModel = viewModel
                )
            }
            composable(OfficialBottomNav.Account.route) {
                OfficialSettingsScreen(
                    onEditProfile = { /* handled at top level via onSettingsClick */ },
                    onLogout = onLogout,
                    onBackClick = { dashboardNavController.navigate(OfficialBottomNav.Home.route) { popUpTo(dashboardNavController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } }
                )
            }
        }
    }
}
// ═══════════════════════════════════════════════════════════════════════════════
// HELPER: Role-based navigation
// ═══════════════════════════════════════════════════════════════════════════════

private fun navigateBasedOnRole(
    navController: androidx.navigation.NavController,
    role: Int,
    popUpFrom: String
) {
    val destination = when (role) {
        AppPreferences.ROLE_OFFICIAL -> Screen.OfficialDashboard.route
        AppPreferences.ROLE_ADMIN -> Screen.AdminDashboard.route
        else -> Screen.Dashboard.route // Default: Citizen
    }
    navController.navigate(destination) {
        popUpTo(popUpFrom) { inclusive = true }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// CITIZEN DASHBOARD (nested NavHost with bottom navigation bar)
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun CitizenDashboard(
    accountViewModel: CitizenAccountViewModel,
    onEditProfile: () -> Unit,
    onAddReport: () -> Unit,
    onNotificationsClick: () -> Unit,
    onLogout: () -> Unit
) {
    val dashboardNavController = rememberNavController()
    val viewModel: CitizenMainViewModel = hiltViewModel()

    val items = listOf(
        BottomNavScreen.Home,
        BottomNavScreen.Reports,
        BottomNavScreen.Account
    )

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
                val navBackStackEntry by dashboardNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .navigationBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { screen ->
                        val selected =
                            currentDestination?.hierarchy?.any { it.route == screen.route } == true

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
                                        dashboardNavController.navigate(screen.route) {
                                            popUpTo(dashboardNavController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = if (selected) selectedContentColor else unselectedContentColor
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(id = screen.title),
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
    ) { innerPadding ->
        NavHost(
            dashboardNavController,
            startDestination = BottomNavScreen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavScreen.Home.route) {
                CitizenHomeScreen(
                    viewModel = viewModel,
                    onReportClick = onAddReport,
                    onViewAllReports = {
                        dashboardNavController.navigate(BottomNavScreen.Reports.route) {
                            popUpTo(dashboardNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(BottomNavScreen.Reports.route) {
                CitizenReportsScreen(viewModel = viewModel)
            }
            composable(BottomNavScreen.Account.route) {
                CitizenAccountScreen(
                    viewModel = accountViewModel,
                    onEditProfile = onEditProfile,
                    onLogout = onLogout
                )
            }
        }
    }
}
