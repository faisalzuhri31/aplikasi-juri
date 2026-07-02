package com.sarah.features.coordinator.screen.attendance

import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sarah.uikit.ui.screen.Screen
import kotlinx.serialization.Serializable

@Serializable
object AttendanceNavigation : Screen

internal fun NavGraphBuilder.attendanceScreen(
    navController: NavController,
) {
    composable<AttendanceNavigation> {
        val viewModel: AttendanceViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        AttendanceScreen(
            state = state,
            event = viewModel::onEvent,
        )
    }
}
