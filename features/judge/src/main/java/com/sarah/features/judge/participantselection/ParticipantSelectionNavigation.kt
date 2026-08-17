package com.sarah.features.judge.participantselection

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
import com.sarah.features.judge.scoring.ScoringNavigation
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class ParticipantSelectionNavigation(
    val groupId: String? = null,
    val roundId: String? = null,
    val cabangId: String? = null,
    val isBrowsing: Boolean = false
) : Screen

internal fun NavGraphBuilder.participantSelectionScreen(navController: NavController) {
    composable<ParticipantSelectionNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: ParticipantSelectionViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        ParticipantSelectionScreen(
            state = state,
            event = viewModel::onEvent,
            hostState = snackbarHostState
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is ParticipantSelectionEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = effect.snackbar)
                            }
                            is ParticipantSelectionEffect.NavigateToScoring ->
                                navController.navigate(
                                    ScoringNavigation(
                                        participantId = effect.participantId,
                                        roundId = effect.roundId,
                                        cabangId = effect.cabangId,
                                        groupId = effect.groupId
                                    )
                                )
                        }
                    }
                }
            }
        }
    }
}