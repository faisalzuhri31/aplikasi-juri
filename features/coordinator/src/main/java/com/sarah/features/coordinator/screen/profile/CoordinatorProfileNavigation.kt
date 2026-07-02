package com.sarah.features.coordinator.screen.profile

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sarah.features.coordinator.CoordinatorActivity
import com.sarah.uikit.ui.screen.Screen
import kotlinx.serialization.Serializable

@Serializable
object CoordinatorProfileNavigation : Screen

internal fun NavGraphBuilder.coordinatorProfileScreen() {
    composable<CoordinatorProfileNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val activity = LocalContext.current as CoordinatorActivity
        val viewModel: CoordinatorProfileViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        CoordinatorProfileScreen(
            state = state,
            event = viewModel::onEvent
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is CoordinatorProfileEffect.NavigateToLogin -> activity.navigateToLogin()
                    }
                }
            }
        }
    }
}
