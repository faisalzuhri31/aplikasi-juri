package com.sarah.features.admin.judgingsession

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
import com.sarah.features.admin.movement.MovementListNavigation
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.serialization.Serializable

@Serializable
data object JudgingSessionListNavigation : Screen

internal fun NavGraphBuilder.judgingSessionListScreen(navController: NavController) {
    composable<JudgingSessionListNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: JudgingSessionListViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        JudgingSessionListScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is JudgingSessionListEffect.ShowSnackbar -> {
                            snackbarHostState.showSnackbar(data = effect.snackbar)
                        }
                        is JudgingSessionListEffect.NavigateToMovementList -> {
                            navController.navigate(MovementListNavigation(effect.sessionId))
                        }
                        JudgingSessionListEffect.NavigateBack -> navController.popBackStack()
                    }
                }
            }
        }
    }
}
