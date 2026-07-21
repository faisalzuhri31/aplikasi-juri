package com.sarah.features.admin.round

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class RoundListNavigation(
    val cabangId: String
) : Screen

internal fun NavGraphBuilder.roundListScreen(navController: NavController) {
    composable<RoundListNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: RoundListViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        RoundListScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is RoundListEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = effect.data)
                            }
                            is RoundListEffect.NavigateToMovementList -> {
                                navController.navigate(
                                    MovementListNavigation(
                                        cabangId = effect.cabangId,
                                        roundId = effect.roundId
                                    )
                                )
                            }
                            RoundListEffect.NavigateBack -> navController.popBackStack()
                        }
                    }
                }
            }
        }
    }
}
