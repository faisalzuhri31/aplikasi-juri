package com.sarah.features.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Moving
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sarah.features.admin.dashboard.AdminDashboardNavigation
import com.sarah.features.admin.dashboard.adminDashboardScreen
import com.sarah.features.admin.judge.form.judgeFormScreen
import com.sarah.features.admin.judge.list.JudgeListNavigation
import com.sarah.features.admin.judge.list.judgeListScreen
import com.sarah.features.admin.movement.MovementListNavigation
import com.sarah.features.admin.movement.movementListScreen
import com.sarah.features.admin.participant.form.participantFormScreen
import com.sarah.features.admin.participant.list.ParticipantListNavigation
import com.sarah.features.admin.participant.list.participantListScreen
import com.sarah.features.admin.profile.ProfileNavigation
import com.sarah.features.admin.profile.profileScreen
import com.sarah.features.admin.statistics.statisticsScreen
import com.sarah.uikit.ui.component.JuriConfirmationDialog
import com.sarah.uikit.ui.screen.Screen

@Composable
internal fun AdminHost(
    modifier: Modifier = Modifier,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val context = LocalContext.current

    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AdminEffect.NavigateToLogin -> {
                    (context as? AdminActivity)?.navigateToLogin()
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
            }
        )
    }

    BackHandler {
        showLogoutDialog = true
    }

    val items = listOf(
        AdminBottomNavItem(
            name = "Juri",
            route = JudgeListNavigation,
            icon = Icons.Default.Group
        ),
        AdminBottomNavItem(
            name = "Peserta",
            route = ParticipantListNavigation,
            icon = Icons.Default.People
        ),
        AdminBottomNavItem(
            name = "Gerakan",
            route = MovementListNavigation,
            icon = Icons.Default.Moving
        ),
        AdminBottomNavItem(
            name = "Profil",
            route = ProfileNavigation,
            icon = Icons.Default.AccountCircle
        )
    )

    val showBottomBar = items.any { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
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
        }
    ) { innerPadding ->
        NavHost(
            modifier = Modifier.padding(innerPadding),
            navController = navController,
            startDestination = AdminDashboardNavigation
        ) {
            adminDashboardScreen(navController)
            statisticsScreen(navController)
            judgeListScreen(navController)
            judgeFormScreen(navController)
            movementListScreen(navController)
            participantListScreen(navController)
            participantFormScreen(navController)
            profileScreen()
        }
    }
}

private data class AdminBottomNavItem(
    val name: String,
    val route: Screen,
    val icon: ImageVector
)
