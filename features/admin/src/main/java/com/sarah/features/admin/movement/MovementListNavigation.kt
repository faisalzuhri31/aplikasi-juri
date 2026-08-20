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
data class MovementListNavigation(
    val cabangId: String,
    val roundId: String,
) : Screen

fun NavController.navigateToMovementList(cabangId: String, roundId: String) {
    navigate(MovementListNavigation(cabangId, roundId))
}

internal fun NavGraphBuilder.movementListScreen(
    navController: NavController,
) {
    composable<MovementListNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: MovementListViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        MovementListScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is MovementListEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = effect.snackbar)
                            }
                            is MovementListEffect.NavigateBack -> navController.popBackStack()
                            is MovementListEffect.NavigateToEdit -> {
                                state.competitionId?.let { compId ->
                                    navController.navigateToMovementEdit(
                                        compId,
                                        state.cabangId ?: "", // Wait, I need to check where cabangId is in state
                                        state.roundId ?: "",
                                        effect.movementId
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
