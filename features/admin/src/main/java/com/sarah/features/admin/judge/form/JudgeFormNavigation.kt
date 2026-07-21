package com.sarah.features.admin.judge.form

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
data class JudgeFormNavigation(
    val uid: String? = null
) : Screen

internal fun NavGraphBuilder.judgeFormScreen(
    navController: NavController,
) {
    composable<JudgeFormNavigation> {
        val localLifecycleOwner = LocalLifecycleOwner.current
        val viewModel: JudgeFormViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        JudgeFormScreen(
            state = state,
            event = viewModel::onEvent,
            snackbarHostState = snackbarHostState,
        )

        LaunchedEffect(viewModel.effect, localLifecycleOwner) {
            localLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is JudgeFormEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = effect.snackbar)
                            }
                            is JudgeFormEffect.NavigateBack -> navController.navigateUp()
                        }
                    }
                }
            }
        }
    }
}