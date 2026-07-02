package com.sarah.features.admin.profile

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
import com.sarah.features.admin.AdminActivity
import com.sarah.features.admin.profile.screen.ProfileScreen
import com.sarah.uikit.ui.screen.Screen
import kotlinx.serialization.Serializable

@Serializable
object ProfileNavigation : Screen

internal fun NavGraphBuilder.profileScreen() {
    composable<ProfileNavigation> {
        val activity = LocalContext.current as AdminActivity
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: ProfileViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        ProfileScreen(
            state = state,
            event = viewModel::onEvent
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        ProfileEffect.NavigateToLogin -> activity.navigateToLogin()
                    }
                }
            }
        }
    }
}
