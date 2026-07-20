package com.sarah.features.judge.scoring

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
import com.sarah.features.judge.cabang.CabangSelectionNavigation
import com.sarah.features.judge.groupselection.GroupSelectionNavigation
import com.sarah.features.judge.sessionselection.SessionSelectionNavigation
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.serialization.Serializable

@Serializable
data class ScoringNavigation(
    val participantId: String,
    val roundId: String,
    val cabangId: String,
    val groupId: String,
    val isBrowsing: Boolean = false,
) : Screen

internal fun NavGraphBuilder.scoringScreen(navController: NavController) {
    composable<ScoringNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: ScoringViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        ScoringScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState,
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is ScoringEffect.ShowSnackbar -> {
                            snackbarHostState.showSnackbar(data = effect.snackbar)
                        }
                        ScoringEffect.NavigateBackToGroupSelection -> navController.navigateUp()
                        ScoringEffect.NavigateBackToSessionSelection -> navController.navigateUp()
                        is ScoringEffect.NavigateToSessionSelection -> {
                            navController.navigate(SessionSelectionNavigation(
                                isBrowsing = effect.isBrowsing,
                                groupId = effect.groupId
                            ))
                        }
                        is ScoringEffect.NavigateToCabangSelection -> {
                            navController.navigate(CabangSelectionNavigation(
                                isBrowsing = effect.isBrowsing,
                                groupId = effect.groupId
                            ))
                        }
                        is ScoringEffect.NavigateToGroupSelection -> {
                            navController.navigate(GroupSelectionNavigation(isBrowsing = effect.isBrowsing))
                        }
                    }
                }
            }
        }
    }
}
