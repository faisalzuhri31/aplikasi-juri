package com.sarah.features.admin.cabang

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
import com.sarah.features.admin.round.RoundListNavigation
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data object CabangListNavigation : Screen

internal fun NavGraphBuilder.cabangListScreen(navController: NavController) {
    composable<CabangListNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: CabangListViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        CabangListScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is CabangListEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = effect.data)
                            }
                            is CabangListEffect.NavigateToRoundList -> {
                                navController.navigate(RoundListNavigation(effect.cabangId))
                            }
                            CabangListEffect.NavigateBack -> navController.popBackStack()
                        }
                    }
                }
            }
        }
    }
}
