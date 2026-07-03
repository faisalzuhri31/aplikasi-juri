package com.sarah.features.judge

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Group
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
import com.sarah.features.judge.groupselection.GroupSelectionNavigation
import com.sarah.features.judge.groupselection.groupSelectionScreen
import com.sarah.features.judge.participantselection.participantSelectionScreen
import com.sarah.features.judge.profile.ProfileJudgeNavigation
import com.sarah.features.judge.profile.profileJudgeScreen
import com.sarah.features.judge.scoring.scoringScreen
import com.sarah.uikit.ui.component.JuriConfirmationDialog
import com.sarah.uikit.ui.screen.Screen

@Composable
internal fun JudgeHost(
    modifier: Modifier = Modifier,
    viewModel: JudgeViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val context = LocalContext.current

    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                JudgeEffect.NavigateToLogin -> {
                    (context as? JudgeActivity)?.navigateToLogin()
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
        JudgeBottomNavItem(
            name = "Dashboard",
            route = GroupSelectionNavigation,
            icon = Icons.Default.Group
        ),
        JudgeBottomNavItem(
            name = "Profil",
            route = ProfileJudgeNavigation,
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
            startDestination = GroupSelectionNavigation
        ) {
            groupSelectionScreen(navController)
            participantSelectionScreen(navController)
            scoringScreen(navController)
            profileJudgeScreen()
        }
    }
}

private data class JudgeBottomNavItem(
    val name: String,
    val route: Screen,
    val icon: ImageVector
)
