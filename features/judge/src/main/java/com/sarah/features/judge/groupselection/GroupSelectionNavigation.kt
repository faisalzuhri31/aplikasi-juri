package com.sarah.features.judge.groupselection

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
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.serialization.Serializable

@Serializable
data class GroupSelectionNavigation(
    val isBrowsing: Boolean = false
) : Screen

internal fun NavGraphBuilder.groupSelectionScreen(navController: NavController) {
    composable<GroupSelectionNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: GroupSelectionViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        GroupSelectionScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState,
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is GroupSelectionEffect.ShowSnackbar -> {
                            snackbarHostState.showSnackbar(data = effect.snackbar)
                        }
                        GroupSelectionEffect.NavigateToParticipantSelection ->
                            navController.navigate(CabangSelectionNavigation())
                        is GroupSelectionEffect.NavigateToSessionSelection ->
                            navController.navigate(CabangSelectionNavigation(
                                isBrowsing = effect.isBrowsing,
                                groupId = effect.groupId
                            ))

                    }
                }
            }
        }
    }
}
