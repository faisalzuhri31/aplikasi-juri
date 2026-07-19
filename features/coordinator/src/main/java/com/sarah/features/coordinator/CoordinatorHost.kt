package com.sarah.features.coordinator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sarah.features.admin.statistics.StatisticsNavigation
import com.sarah.features.admin.statistics.statisticsScreen
import com.sarah.features.coordinator.screen.attendance.AttendanceNavigation
import com.sarah.features.coordinator.screen.attendance.attendanceScreen
import com.sarah.features.coordinator.screen.profile.CoordinatorProfileNavigation
import com.sarah.features.coordinator.screen.profile.coordinatorProfileScreen
import com.sarah.uikit.ui.component.JuriConfirmationDialog
import com.sarah.uikit.ui.screen.Screen
import androidx.compose.material.icons.filled.BarChart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CoordinatorHost(
    modifier: Modifier = Modifier,
    viewModel: CoordinatorViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var showLogoutDialog by remember { mutableStateOf(value = false) }

    LaunchedEffect(viewModel.effect, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    CoordinatorEffect.NavigateToLogin -> {
                        (context as? CoordinatorActivity)?.navigateToLogin()
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        JuriConfirmationDialog(
            onDismissRequest = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            },
        )
    }

    BackHandler {
        showLogoutDialog = true
    }

    val items = listOf(
        CoordinatorBottomNavItem(
            name = "Absensi",
            route = AttendanceNavigation,
            icon = Icons.Default.Checklist,
        ),
        CoordinatorBottomNavItem(
            name = "Statistik",
            route = StatisticsNavigation,
            icon = Icons.Default.BarChart,
        ),
        CoordinatorBottomNavItem(
            name = "Profil",
            route = CoordinatorProfileNavigation,
            icon = Icons.Default.AccountCircle,
        ),
    )

    val title = when {
        currentDestination?.hierarchy?.any { it.hasRoute(AttendanceNavigation::class) } == true -> "Absensi Peserta"
        currentDestination?.hierarchy?.any { it.hasRoute(StatisticsNavigation::class) } == true -> "Statistik Nilai"
        currentDestination?.hierarchy?.any { it.hasRoute(CoordinatorProfileNavigation::class) } == true -> "Profil Saya"
        else -> "Koordinator"
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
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
                        },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            modifier = Modifier.padding(paddingValues = innerPadding),
            navController = navController,
            startDestination = AttendanceNavigation,
        ) {
            attendanceScreen()
            statisticsScreen(navController = navController)
            coordinatorProfileScreen()
        }
    }
}

private data class CoordinatorBottomNavItem(
    val name: String,
    val route: Screen,
    val icon: ImageVector,
)
