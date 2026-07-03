package com.sarah.features.onboarding

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sarah.features.onboarding.screen.OnboardingScreen
import com.sarah.features.onboarding.screen.OnboardingViewModel
import com.sarah.navigation.LoginNavigation
import com.sarah.uikit.ui.theme.JuriAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingActivity : ComponentActivity() {

    @Inject
    lateinit var loginNavigation: LoginNavigation

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: OnboardingViewModel = hiltViewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()

            JuriAppTheme {
                OnboardingScreen(
                    state = state,
                    event = viewModel::onEvent,
                    onFinished = {
                        val intent = loginNavigation.navigateToLogin(this)
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}