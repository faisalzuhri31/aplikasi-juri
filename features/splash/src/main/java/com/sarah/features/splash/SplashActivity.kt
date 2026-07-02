package com.sarah.features.splash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sarah.features.splash.screen.SplashScreen
import com.sarah.navigation.AdminNavigation
import com.sarah.navigation.CoordinatorNavigation
import com.sarah.navigation.JudgeNavigation
import com.sarah.navigation.LoginNavigation
import com.sarah.uikit.ui.theme.JuriAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashActivity : ComponentActivity() {

    @Inject
    lateinit var loginNavigation: LoginNavigation

    @Inject
    lateinit var adminNavigation: AdminNavigation

    @Inject
    lateinit var coordinatorNavigation: CoordinatorNavigation

    @Inject
    lateinit var judgeNavigation: JudgeNavigation

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: SplashViewModel = viewModel()
            val destination by viewModel.destination.collectAsStateWithLifecycle()

            JuriAppTheme {
                SplashScreen(
                    destination = destination,
                    onNavigateToLogin = {
                        val intent = loginNavigation.navigateToLogin(context = this)
                        startActivity(intent)
                    },
                    onNavigateToOnboarding = {
                        val intent = loginNavigation.navigateToLogin(context = this)
                        startActivity(intent)
                    },
                    onNavigateToJudgeDashboard = {
                        val intent = judgeNavigation.navigateToGroupSelection(context = this)
                        startActivity(intent)
                    },
                    onNavigateToAdminDashboard = {
                        val intent = adminNavigation.navigateToJudgeActivity(context = this)
                        startActivity(intent)
                    },
                    onNavigateToCoordinatorDashboard = {
                        val intent = coordinatorNavigation.navigateToCoordinator(context = this)
                        startActivity(intent)
                    }
                )
            }
        }
    }
}