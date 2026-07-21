package com.sarah.features.admin.judge.list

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
import com.sarah.features.admin.judge.form.JudgeFormNavigation
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.screen.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
object JudgeListNavigation : Screen

internal fun NavGraphBuilder.judgeListScreen(
    navController: NavController,
) {
    composable<JudgeListNavigation> {
        val localLifecycleOwner = LocalLifecycleOwner.current
        val viewModel: JudgeListViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = rememberJuriSnackbarHostState()

        JudgeListScreen(
            state = state,
            onAddClick = viewModel::onAddClick,
            onJudgeClick = viewModel::onJudgeClick,
            snackbarHostState = snackbarHostState,
        )

        LaunchedEffect(viewModel.effect, localLifecycleOwner) {
            localLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is JudgeListEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = effect.snackbar)
                            }
                            is JudgeListEffect.NavigateToCreate -> navController.navigate(JudgeFormNavigation())
                            is JudgeListEffect.NavigateToEdit -> navController.navigate(JudgeFormNavigation(uid = effect.uid))
                        }
                    }
                }
            }
        }
    }
}
