package com.sarah.features.admin.movement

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
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class MovementEditNavigation(
    val competitionId: String,
    val cabangId: String,
    val roundId: String,
    val movementId: String,
) : Screen

fun NavController.navigateToMovementEdit(
    competitionId: String,
    cabangId: String,
    roundId: String,
    movementId: String,
) {
    navigate(MovementEditNavigation(competitionId, cabangId, roundId, movementId))
}

fun NavGraphBuilder.movementEditScreen(
    navController: NavController,
) {
    composable<MovementEditNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: MovementEditViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        MovementEditScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState,
            onBack = { navController.popBackStack() }
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is MovementEditEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = effect.snackbar)
                            }
                            is MovementEditEffect.NavigateBack -> {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }
        }
    }
}
