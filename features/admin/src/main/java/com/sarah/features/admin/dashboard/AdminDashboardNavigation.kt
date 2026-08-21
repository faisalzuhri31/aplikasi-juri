package com.sarah.features.admin.dashboard

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sarah.features.admin.judge.list.JudgeListNavigation
import com.sarah.features.admin.cabang.CabangListNavigation
import com.sarah.features.admin.movement.MovementListNavigation
import com.sarah.features.admin.participant.list.ParticipantListNavigation
import com.sarah.features.admin.statistics.StatisticsNavigation
import com.sarah.features.admin.attendance.AttendanceNavigation
import com.sarah.uikit.ui.screen.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data object AdminDashboardNavigation : Screen

internal fun NavGraphBuilder.adminDashboardScreen(navController: NavController) {
    composable<AdminDashboardNavigation> {
        val viewModel: AdminDashboardViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val lifecycleOwner = LocalLifecycleOwner.current

        AdminDashboardScreen(
            state = state,
            event = viewModel::onEvent
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            AdminDashboardEffect.NavigateToJudgeList -> navController.navigate(
                                JudgeListNavigation
                            )
                            AdminDashboardEffect.NavigateToParticipantList -> navController.navigate(
                                ParticipantListNavigation
                            )
                            AdminDashboardEffect.NavigateToStatistics -> {
                                navController.navigate(StatisticsNavigation)
                            }
                            AdminDashboardEffect.NavigateToSessionList -> navController.navigate(
                                CabangListNavigation
                            )
                            AdminDashboardEffect.NavigateToAttendance -> navController.navigate(
                                AttendanceNavigation
                            )
                        }
                    }
                }
            }
        }
    }
}