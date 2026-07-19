package com.sarah.features.judge

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Group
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
import com.sarah.features.judge.cabang.CabangSelectionNavigation
import com.sarah.features.judge.cabang.cabangSelectionScreen
import com.sarah.features.judge.groupselection.GroupSelectionNavigation
import com.sarah.features.judge.groupselection.groupSelectionScreen
import com.sarah.features.judge.participantselection.ParticipantSelectionNavigation
import com.sarah.features.judge.participantselection.participantSelectionScreen
import com.sarah.features.judge.profile.ProfileJudgeNavigation
import com.sarah.features.judge.profile.profileJudgeScreen
import com.sarah.features.judge.scoring.ScoringNavigation
import com.sarah.features.judge.scoring.scoringScreen
import com.sarah.features.judge.sessionselection.SessionSelectionNavigation
import com.sarah.features.judge.sessionselection.sessionSelectionScreen
import com.sarah.uikit.ui.component.JuriConfirmationDialog
import com.sarah.uikit.ui.screen.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun JudgeHost(
    modifier: Modifier = Modifier,
    viewModel: JudgeViewModel = hiltViewModel(),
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
                    JudgeEffect.NavigateToLogin -> {
                        (context as? JudgeActivity)?.navigateToLogin()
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
        JudgeBottomNavItem(
            name = "Dashboard",
            route = GroupSelectionNavigation(),
            icon = Icons.Default.Group,
        ),
        JudgeBottomNavItem(
            name = "Profil",
            route = ProfileJudgeNavigation,
            icon = Icons.Default.AccountCircle,
        ),
    )

    val currentItem = items.find { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
    }

    val title = when {
        currentDestination?.hierarchy?.any { it.hasRoute(GroupSelectionNavigation::class) } == true -> "Pilih Kelompok"
        currentDestination?.hierarchy?.any { it.hasRoute(CabangSelectionNavigation::class) } == true -> "Pilih Cabang"
        currentDestination?.hierarchy?.any { it.hasRoute(SessionSelectionNavigation::class) } == true -> "Pilih Sesi"
        currentDestination?.hierarchy?.any { it.hasRoute(ParticipantSelectionNavigation::class) } == true -> "Pilih Peserta"
        currentDestination?.hierarchy?.any { it.hasRoute(ScoringNavigation::class) } == true -> "Penilaian"
        currentDestination?.hierarchy?.any { it.hasRoute(ProfileJudgeNavigation::class) } == true -> "Profil Saya"
        else -> "Juri"
    }

    val showBottomBar = currentItem != null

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
            modifier = Modifier.padding(innerPadding),
            navController = navController,
            startDestination = GroupSelectionNavigation()
        ) {
            groupSelectionScreen(navController)
            cabangSelectionScreen(navController)
            sessionSelectionScreen(navController)
            participantSelectionScreen(navController)
            scoringScreen(navController)
            profileJudgeScreen()
        }
    }
}

private data class JudgeBottomNavItem(
    val name: String,
    val route: Screen,
    val icon: ImageVector,
)
