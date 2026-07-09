package com.example.ballighandroidapp.features.admin.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.components.CitizenReportCard
import com.example.ballighandroidapp.features.admin.viewmodel.AdminViewModel
import com.example.ballighandroidapp.features.employee.reportdetailsemployee.view.EmployeeReportDetailsScreen
import com.example.ballighandroidapp.helpers.local.data.entities.UserEntity
import com.example.ballighandroidapp.ui.theme.Primary

private object AdminRoutes {
    const val HOME = "admin_home"
    const val USERS = "admin_users"
    const val ACCOUNT = "admin_account"
    const val ALL_REPORTS = "admin_all_reports"
    const val USER_DETAILS = "admin_user_details/{nationalId}"
    const val REPORT_DETAILS = "admin_report_details/{reportId}"

    fun userDetails(nationalId: String) = "admin_user_details/$nationalId"
    fun reportDetails(reportId: Int) = "admin_report_details/$reportId"
}

sealed class AdminBottomNav(val route: String, val titleRes: Int, val icon: ImageVector, val unselectedIcon: ImageVector) {
    object Home : AdminBottomNav(AdminRoutes.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home)
    object Users : AdminBottomNav(AdminRoutes.USERS, R.string.role_citizens, Icons.Filled.People, Icons.Outlined.People)
    object Analytics : AdminBottomNav("admin_analytics", R.string.nav_analytics, Icons.Filled.PieChart, Icons.Outlined.PieChart)
    object Account : AdminBottomNav(AdminRoutes.ACCOUNT, R.string.nav_my_account, Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun AdminDashboardScreen(
    rootNavController: NavController,
    viewModel: AdminViewModel,
    onLogout: () -> Unit
) {
    val adminNavController = rememberNavController()

    Scaffold(
        containerColor = Color(0xFFF1F4F9),
        topBar = {
            AdminTopBar(onNotificationsClick = { rootNavController.navigate("notifications") })
        },
        bottomBar = {
            AdminBottomBar(adminNavController)
        }
    ) { innerPadding ->
        NavHost(
            navController = adminNavController,
            startDestination = AdminRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AdminRoutes.HOME) {
                AdminHomeScreen(viewModel, adminNavController)
            }
            composable(AdminRoutes.USERS) {
                ManageUsersScreen(viewModel, adminNavController)
            }
            composable(AdminRoutes.ACCOUNT) {
                AdminAccountScreen(onLogout)
            }
            composable(AdminRoutes.ALL_REPORTS) {
                AdminAllReportsScreen(viewModel, adminNavController)
            }
            composable(
                route = AdminRoutes.USER_DETAILS,
                arguments = listOf(navArgument("nationalId") { type = NavType.StringType })
            ) { backStackEntry ->
                val nationalId = backStackEntry.arguments?.getString("nationalId") ?: ""
                AdminUserDetailsScreen(nationalId, viewModel, adminNavController)
            }

            composable(
                route = AdminRoutes.REPORT_DETAILS,
                arguments = listOf(navArgument("reportId") { type = NavType.IntType })
            ) { backStackEntry ->
                val reportId = backStackEntry.arguments?.getInt("reportId") ?: 0

                EmployeeReportDetailsScreen(
                    reportId = reportId,
                    onBack = { adminNavController.popBackStack() }
                )
            }
            composable("admin_analytics") {
                AdminAnalyticsMockScreen()
            }
        }
    }
}

@Composable
fun AdminTopBar(onNotificationsClick: () -> Unit) {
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
}

@Composable
fun AdminBottomBar(navController: NavHostController) {
    val items = listOf(AdminBottomNav.Home,  AdminBottomNav.Analytics, AdminBottomNav.Account)
    val selectedPillColor = Color(0xFFD3E3DC)
    val selectedContentColor = Color(0xFF1B4332)
    val unselectedContentColor = Color(0xFF6B6B6B)

    Surface(
        color = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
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
                val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true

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
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) screen.icon else screen.unselectedIcon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = if (selected) selectedContentColor else unselectedContentColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(id = screen.titleRes),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(viewModel: AdminViewModel, navController: NavHostController) {
    val reports by viewModel.allReports.collectAsState()
    val users by viewModel.allUsers.collectAsState()
    val solvedCount = reports.count { it.status == 3 }

    var recentUsersSearchQuery by remember { mutableStateOf("") }

    val recentUsers = users.take(5).filter {
        it.fullName.contains(recentUsersSearchQuery, ignoreCase = true) ||
                it.nationalID.contains(recentUsersSearchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(
                text = stringResource(id = R.string.admin_overview),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard(
                    title = stringResource(id = R.string.admin_total_reports),
                    count = reports.size.toString(),
                    icon = Icons.Outlined.Assignment,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { navController.navigate(AdminRoutes.ALL_REPORTS) }
                )
                StatCard(
                    title = stringResource(id = R.string.admin_solved_count),
                    count = solvedCount.toString(),
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = stringResource(id = R.string.admin_recent_users),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
        }

        item {
            OutlinedTextField(
                value = recentUsersSearchQuery,
                onValueChange = { recentUsersSearchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(id = R.string.admin_search_users_label)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )
        }

        items(recentUsers) { user ->
            UserCard(user) {
                navController.navigate(AdminRoutes.userDetails(user.nationalID))
            }
        }
    }
}

@Composable
fun ManageUsersScreen(viewModel: AdminViewModel, navController: NavHostController) {
    val users by viewModel.allUsers.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableIntStateOf(-1) }

    val filteredUsers = users.filter {
        (it.fullName.contains(searchQuery, ignoreCase = true) || it.nationalID.contains(searchQuery)) &&
                (selectedStatus == -1 || it.accountStatus == selectedStatus)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(id = R.string.admin_search_users_label)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf(
                stringResource(id = R.string.status_all) to -1,
                stringResource(id = R.string.status_active) to 1,
                stringResource(id = R.string.status_inactive) to 0,
                stringResource(id = R.string.status_blocked) to 2
            )
            filters.forEach { (label, status) ->
                FilterChip(
                    selected = selectedStatus == status,
                    onClick = { selectedStatus = status },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Primary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredUsers) { user ->
                UserCard(user) {
                    navController.navigate(AdminRoutes.userDetails(user.nationalID))
                }
            }
        }
    }
}

@Composable
fun AdminUserDetailsScreen(nationalId: String, viewModel: AdminViewModel, navController: NavHostController) {
    val users by viewModel.allUsers.collectAsState()
    val reports by viewModel.allReports.collectAsState()

    val user = users.find { it.nationalID == nationalId }
    val userReports = reports.filter { it.userID == user?.userID }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(id = R.string.action_back))
                }
                Text(
                    stringResource(id = R.string.admin_user_details),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!user?.profilePhotoPath.isNullOrEmpty()) {
                    AsyncImage(
                        model = user?.profilePhotoPath,
                        contentDescription = null,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(id = R.drawable.metaphoto1),
                        error = painterResource(id = R.drawable.metaphoto1)
                    )
                } else {
                    Surface(
                        modifier = Modifier.size(96.dp),
                        shape = CircleShape,
                        color = Primary.copy(alpha = 0.08f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.padding(22.dp),
                            tint = Primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = user?.fullName ?: stringResource(id = R.string.status_in_execution),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = nationalId,
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                user?.let {
                    AdminStatusBadge(status = it.accountStatus)
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { user?.let { viewModel.activateUser(it.userID) } },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(stringResource(id = R.string.admin_activate_account), fontSize = 12.sp) }
                    Button(
                        onClick = { user?.let { viewModel.deactivateUser(it.userID) } },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(stringResource(id = R.string.status_inactive), fontSize = 12.sp) }
                    Button(
                        onClick = { user?.let { viewModel.blockUser(it.userID) } },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(stringResource(id = R.string.admin_block_account), fontSize = 12.sp) }
                }
            }
        }

        item {
            Text(
                text = stringResource(id = R.string.admin_user_reports_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
        }

        if (userReports.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(id = R.string.admin_user_reports_title),
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(userReports) { report ->
                CitizenReportCard(
                    report = report,
                    onClick = { navController.navigate(AdminRoutes.reportDetails(report.reportID)) }
                )
            }
        }
    }
}

@Composable
fun AdminAccountScreen(onLogout: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Surface(
                modifier = Modifier.size(120.dp),
                shape = CircleShape,
                color = Primary.copy(alpha = 0.08f),
                tonalElevation = 2.dp
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    modifier = Modifier.padding(28.dp),
                    tint = Primary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(id = R.string.admin_panel_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                color = Primary.copy(alpha = 0.15f),
                shape = RoundedCornerShape(100.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.admin_role_title),
                    color = Primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = stringResource(id = R.string.admin_secure_account_title), fontSize = 14.sp, color = Color.Gray)
                    }
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = stringResource(id = R.string.admin_system_security_settings), fontSize = 14.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(id = R.string.admin_logout), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        }
    }
}

@Composable
fun AdminAllReportsScreen(viewModel: AdminViewModel, navController: NavHostController) {
    val reports by viewModel.allReports.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(id = R.string.action_back))
            }
            Text(stringResource(id = R.string.admin_total_reports), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(reports) { report ->
                CitizenReportCard(
                    report = report,
                    onClick = { navController.navigate(AdminRoutes.reportDetails(report.reportID)) }
                )
            }
        }
    }
}

@Composable
fun StatCard(title: String, count: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, contentDescription = null, tint = Primary)
            Column {
                Text(count, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Primary)
                Text(title, fontSize = 13.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun UserCard(user: UserEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!user.profilePhotoPath.isNullOrEmpty()) {
                AsyncImage(
                    model = user.profilePhotoPath,
                    contentDescription = null,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = R.drawable.metaphoto1),
                    error = painterResource(id = R.drawable.metaphoto1)
                )
            } else {
                Surface(modifier = Modifier.size(50.dp), shape = CircleShape, color = Primary.copy(alpha = 0.05f)) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.padding(12.dp), tint = Primary)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.fullName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(user.nationalID, color = Color.Gray, fontSize = 13.sp)
            }
            AdminStatusBadge(user.accountStatus)
        }
    }
}

@Composable
fun AdminStatusBadge(status: Int) {
    val (label, color, bgColor) = when (status) {
        1 -> Triple(stringResource(id = R.string.status_active), Color(0xFF047857), Color(0xFFF0FDF4))
        2 -> Triple(stringResource(id = R.string.status_blocked), Color.Red, Color(0xFFFEF2F2))
        else -> Triple(stringResource(id = R.string.status_inactive), Color(0xFFB45309), Color(0xFFFFFBEB))
    }

    Surface(color = bgColor, shape = RoundedCornerShape(12.dp)) {
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}