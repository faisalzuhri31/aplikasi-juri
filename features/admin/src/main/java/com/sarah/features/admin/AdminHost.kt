package com.sarah.features.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Moving
import androidx.compose.material.icons.filled.People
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
import com.sarah.features.admin.attendance.attendanceScreen
import com.sarah.features.admin.cabang.CabangListNavigation
import com.sarah.features.admin.cabang.cabangListScreen
import com.sarah.features.admin.dashboard.AdminDashboardNavigation
import com.sarah.features.admin.dashboard.adminDashboardScreen
import com.sarah.features.admin.judge.form.judgeFormScreen
import com.sarah.features.admin.judge.list.JudgeListNavigation
import com.sarah.features.admin.judge.list.judgeListScreen
import com.sarah.features.admin.movement.movementEditScreen
import com.sarah.features.admin.movement.movementListScreen
import com.sarah.features.admin.participant.form.participantFormScreen
import com.sarah.features.admin.participant.list.ParticipantListNavigation
import com.sarah.features.admin.participant.list.participantListScreen
import com.sarah.features.admin.profile.ProfileNavigation
import com.sarah.features.admin.profile.profileScreen
import com.sarah.features.admin.round.roundListScreen
import com.sarah.features.admin.statistics.StatisticsNavigation
import com.sarah.features.admin.statistics.detailPenilaianScreen
import com.sarah.features.admin.statistics.statisticsScreen
import com.sarah.uikit.ui.component.JuriConfirmationDialog
import com.sarah.uikit.ui.screen.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminHost(
    modifier: Modifier = Modifier,
    viewModel: AdminViewModel = hiltViewModel(),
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
                    AdminEffect.NavigateToLogin -> {
                        (context as? AdminActivity)?.navigateToLogin()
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
        AdminBottomNavItem(
            name = "Juri",
            route = JudgeListNavigation,
            icon = Icons.Default.Group,
        ),
        AdminBottomNavItem(
            name = "Peserta",
            route = ParticipantListNavigation,
            icon = Icons.Default.People,
        ),
        AdminBottomNavItem(
            name = "Cabang",
            route = CabangListNavigation,
            icon = Icons.Default.Moving,
        ),
        AdminBottomNavItem(
            name = "Profil",
            route = ProfileNavigation,
            icon = Icons.Default.AccountCircle,
        ),
    )

    val currentItem = items.find { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
    }

    val isDashboard = currentDestination?.hierarchy?.any { it.hasRoute(AdminDashboardNavigation::class) } == true
    val isStatistics = currentDestination?.hierarchy?.any { it.hasRoute(StatisticsNavigation::class) } == true
    val showBottomBar = (currentItem != null || isDashboard) && !isStatistics
    val showTopBar = !isStatistics

    val title = when {
        isDashboard -> "Dashboard Admin"
        currentItem != null -> when (currentItem.route) {
            is JudgeListNavigation -> "Manajemen Juri"
            is ParticipantListNavigation -> "Peserta Lomba"
            is CabangListNavigation -> "Manajemen Cabang"
            is ProfileNavigation -> "Profil Saya"
            else -> currentItem.name
        }
        else -> "Admin"
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            if (showTopBar) {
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
            }
        },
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
                            },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            modifier = Modifier.padding(paddingValues = innerPadding),
            navController = navController,
            startDestination = AdminDashboardNavigation,
        ) {
            adminDashboardScreen(navController = navController)
            statisticsScreen(navController = navController)
            detailPenilaianScreen(navController = navController)
            attendanceScreen()
            judgeListScreen(navController = navController)
            judgeFormScreen(navController = navController)
            cabangListScreen(navController = navController)
            roundListScreen(navController = navController)
            movementListScreen(navController = navController)
            movementEditScreen(navController = navController)
            participantListScreen(navController = navController)
            participantFormScreen(navController = navController)
            profileScreen()
        }
    }
}

private data class AdminBottomNavItem(
    val name: String,
    val route: Screen,
    val icon: ImageVector,
)
