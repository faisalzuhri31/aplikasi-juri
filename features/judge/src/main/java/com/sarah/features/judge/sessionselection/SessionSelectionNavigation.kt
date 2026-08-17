package com.sarah.features.judge.sessionselection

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
import com.sarah.features.judge.participantselection.ParticipantSelectionNavigation
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class SessionSelectionNavigation(
    val groupId: String? = null,
    val cabangId: String? = null,
    val isBrowsing: Boolean = false
) : Screen

internal fun NavGraphBuilder.sessionSelectionScreen(navController: NavController) {
    composable<SessionSelectionNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: SessionSelectionViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        SessionSelectionScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState,
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is SessionSelectionEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = effect.snackbar)
                            }
                            is SessionSelectionEffect.NavigateToParticipantSelection ->
                                navController.navigate(
                                    ParticipantSelectionNavigation(
                                        isBrowsing = effect.isBrowsing,
                                        groupId = effect.groupId,
                                        roundId = effect.roundId,
                                        cabangId = effect.cabangId
                                    )
                                )
                        }
                    }
                }
            }
        }
    }
}
