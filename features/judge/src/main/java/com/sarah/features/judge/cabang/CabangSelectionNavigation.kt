package com.sarah.features.judge.cabang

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
import com.sarah.features.judge.sessionselection.SessionSelectionNavigation
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class CabangSelectionNavigation(
    val groupId: String? = null,
    val isBrowsing: Boolean = false
) : Screen

internal fun NavGraphBuilder.cabangSelectionScreen(navController: NavController) {
    composable<CabangSelectionNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: CabangSelectionViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        CabangSelectionScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState,
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is CabangSelectionEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = effect.data)
                            }
                            is CabangSelectionEffect.NavigateToSessionSelection ->
                                navController.navigate(SessionSelectionNavigation(
                                    groupId = effect.groupId,
                                    cabangId = effect.cabangId
                                ))
                        }
                    }
                }
            }
        }
    }
}
