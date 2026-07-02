package com.sarah.features.coordinator

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sarah.features.coordinator.screen.attendance.AttendanceNavigation
import com.sarah.features.coordinator.screen.attendance.attendanceScreen
import com.sarah.features.coordinator.screen.profile.CoordinatorProfileNavigation
import com.sarah.features.coordinator.screen.profile.coordinatorProfileScreen
import com.sarah.uikit.ui.screen.Screen

@Composable
internal fun CoordinatorHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val items = listOf(
        CoordinatorBottomNavItem(
            name = "Absensi",
            route = AttendanceNavigation,
            icon = Icons.Default.Checklist
        ),
        CoordinatorBottomNavItem(
            name = "Profil",
            route = CoordinatorProfileNavigation,
            icon = Icons.Default.AccountCircle
        )
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.hasRoute(item.route::class)
                    } == true
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.name) },
                        label = { Text(item.name) },
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            modifier = Modifier.padding(innerPadding),
            navController = navController,
            startDestination = AttendanceNavigation
        ) {
            attendanceScreen(navController)
            coordinatorProfileScreen()
        }
    }
}

private data class CoordinatorBottomNavItem(
    val name: String,
    val route: Screen,
    val icon: ImageVector
)
