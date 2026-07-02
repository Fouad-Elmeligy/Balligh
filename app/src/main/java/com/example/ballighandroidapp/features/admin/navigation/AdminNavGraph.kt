package com.example.ballighandroidapp.features.admin.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ballighandroidapp.features.admin.view.AdminDashboardScreen
import com.example.ballighandroidapp.features.admin.view.ReportsScreen
import com.example.ballighandroidapp.features.admin.viewmodel.AdminViewModel

@Composable
fun AdminNavGraph(
    rootNavController: NavHostController,
    onLogout: () -> Unit
) {
    // 💡 إنشاء كائن تحكم داخلي مستقل يمنع الكراش
    val adminNavController = rememberNavController()
    val adminViewModel: AdminViewModel = hiltViewModel()

    NavHost(
        navController = adminNavController,
        startDestination = "admin_dashboard"
    ) {
        composable("admin_dashboard") {
            AdminDashboardScreen(
                rootNavController = rootNavController,
                viewModel = adminViewModel,
                onLogout = onLogout
            )
        }

        composable("admin_all_reports") {
            ReportsScreen(
                viewModel = adminViewModel,
                onBackClick = { adminNavController.popBackStack() }
            )
        }
    }
}