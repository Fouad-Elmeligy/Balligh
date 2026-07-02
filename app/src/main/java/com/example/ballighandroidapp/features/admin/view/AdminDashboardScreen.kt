package com.example.ballighandroidapp.features.admin.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ballighandroidapp.helpers.local.data.entities.UserEntity
import com.example.ballighandroidapp.features.admin.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    rootNavController: NavHostController,
    viewModel: AdminViewModel, // نمرر الـ ViewModel هنا
    onLogout: () -> Unit
) {
    val subNavController = rememberNavController()
    val navBackStackEntry by subNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val tabs = listOf(
        Pair("admin_home", "الرئيسية"),
        Pair("admin_users", "المستخدمين"),
        Pair("admin_account", "حسابي")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Balligh Admin Panel", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Notifications, contentDescription = null)
                    }
                }
            )
        },
        bottomBar = {
            if (tabs.any { it.first == currentRoute } || currentRoute == null) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val isSelected = currentRoute == tab.first || (currentRoute == null && tab.first == "admin_home")
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != tab.first) {
                                    subNavController.navigate(tab.first) {
                                        popUpTo("admin_home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            label = { Text(tab.second) },
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(width = 40.dp, height = 4.dp)
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(2.dp))
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavHost(navController = subNavController, startDestination = "admin_home") {
                composable("admin_home") {
                    AdminHomePage(
                        viewModel = viewModel,
                        onReportsClick = { rootNavController.navigate("admin_all_reports") },
                        onUserClick = { id -> subNavController.navigate("admin_user_details/$id") }
                    )
                }
                composable("admin_users") {
                    AdminUsersPage(
                        viewModel = viewModel,
                        onUserClick = { id -> subNavController.navigate("admin_user_details/$id") }
                    )
                }
                composable("admin_account") {
                    AdminAccountPage(onLogout)
                }
                composable("admin_user_details/{nationalId}") { backStackEntry ->
                    val nationalId = backStackEntry.arguments?.getString("nationalId") ?: ""
                    AdminUserDetailsPage(
                        nationalId = nationalId,
                        viewModel = viewModel,
                        onBack = { subNavController.popBackStack() }
                    )
                }
            }
        }
    }
}

/* -------------------- PAGE 1: HOME -------------------- */
@Composable
fun AdminHomePage(viewModel: AdminViewModel, onReportsClick: () -> Unit, onUserClick: (Int) -> Unit) {
    val users by viewModel.allUsers.collectAsState()
    val reports by viewModel.allReports.collectAsState()

    Column(Modifier.padding(16.dp)) {
        Text("نظرة عامة", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Card(modifier = Modifier.weight(1f).clickable { onReportsClick() }) {
                Column(Modifier.padding(16.dp)) {
                    Text("إجمالي البلاغات")
                    Text("${reports.size}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium)
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                // فلترة البلاغات التي تم حلها بناءً على الـ DAO (مثال status = 2 يعني تم الحل)
                val solvedCount = reports.count { it.status == 2 }
                Column(Modifier.padding(16.dp)) {
                    Text("تم الحل")
                    Text("$solvedCount", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("أحدث المستخدمين المسجلين", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(users.take(5)) { user -> // عرض أول 5 مستخدمين كـ أحدث داتا
                UserCard(user) { user.userID?.let { onUserClick(it) } }
            }
        }
    }
}

/* -------------------- PAGE 2: USERS -------------------- */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersPage(viewModel: AdminViewModel, onUserClick: (Int) -> Unit) {
    var search by remember { mutableStateOf("") }
    val users by viewModel.allUsers.collectAsState()

    Column(Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("بحث بالاسم أو الرقم القومي") }
        )
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val filteredList = users.filter {
                it.fullName.contains(search, ignoreCase = true) || it.nationalID.contains(search)
            }
            items(filteredList) { user ->
                UserCard(user) { user.userID?.let { onUserClick(it) } }
            }
        }
    }
}

/* -------------------- PAGE 3: USER DETAILS -------------------- */
@Composable
fun AdminUserDetailsPage(nationalId: String, viewModel: AdminViewModel, onBack: () -> Unit) {
    val users by viewModel.allUsers.collectAsState()
    val reports by viewModel.allReports.collectAsState()

    // البحث عن الـ Entity بالـ ID أو الـ NationalID
    val user = users.find { it.userID.toString() == nationalId || it.nationalID == nationalId }

    Column(Modifier.padding(16.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
        Spacer(Modifier.height(12.dp))

        user?.let { currentEntity ->
            Box(modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.LightGray))
            Spacer(Modifier.height(8.dp))
            Text(currentEntity.fullName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Text("الرقم القومي: ${currentEntity.nationalID}", color = Color.Gray)
            Text("المنطقة: ${currentEntity.district}", color = Color.Gray)

            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { currentEntity.userID?.let { viewModel.activateUser(it) } },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) { Text("تنشيط الحساب") }

                Button(
                    onClick = { currentEntity.userID?.let { viewModel.blockUser(it) } },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("حظر الحساب") }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("بلاغات هذا المستخدم", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            val userReports = reports.filter { it.userID == currentEntity.userID }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(userReports) { report ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(report.title, modifier = Modifier.padding(16.dp))
                    }
                }
            }
        } ?: Text("لم يتم العثور على بيانات المستخدم")
    }
}

/* -------------------- PAGE 4: ACCOUNT -------------------- */
@Composable
fun AdminAccountPage(onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("حساب المسؤول الآمن", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onLogout, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
            Text("تسجيل الخروج")
        }
    }
}

/* -------------------- REUSABLE USER CARD -------------------- */
@Composable
fun UserCard(user: UserEntity, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(user.fullName, fontWeight = FontWeight.Bold)
                Text("الرقم القومي: ${user.nationalID}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            // حساب الحالة بناءً على الـ accountStatus الخاص بالـ Entity بتاعتك (1 = نشط، 2 = محظور)
            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(if (user.accountStatus == 1) Color.Green else Color.Red))
        }
    }
}