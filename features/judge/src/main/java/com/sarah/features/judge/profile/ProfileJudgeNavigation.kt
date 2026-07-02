package com.sarah.features.judge.profile

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sarah.features.judge.JudgeActivity
import com.sarah.features.judge.profile.screen.ProfileJudgeScreen
import com.sarah.uikit.ui.screen.Screen
import kotlinx.serialization.Serializable

@Serializable
data object ProfileJudgeNavigation : Screen

internal fun NavGraphBuilder.profileJudgeScreen() {
    composable<ProfileJudgeNavigation> {
        val activity = LocalContext.current as JudgeActivity
        val viewModel: ProfileJudgeViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val lifecycleOwner = LocalLifecycleOwner.current

        ProfileJudgeScreen(
            state = state,
            event = viewModel::onEvent
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        ProfileJudgeEffect.NavigateToLogin -> activity.navigateToLogin()
                    }
                }
            }
        }
    }
}
