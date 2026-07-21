package com.sarah.features.coordinator.screen.attendance

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
object AttendanceNavigation : Screen

internal fun NavGraphBuilder.attendanceScreen() {
    composable<AttendanceNavigation> {
        val viewModel: AttendanceViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()
        val lifecycleOwner = LocalLifecycleOwner.current

        AttendanceScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { event ->
                        when (event) {
                            is AttendanceEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = event.snackbar)
                            }
                        }
                    }
                }
            }
        }
    }
}
