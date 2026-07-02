package com.sarah.features.splash.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.sarah.domain.destination.SplashDestination
import com.sarah.features.splash.content.SplashContent

@Composable
fun SplashScreen(
    destination: SplashDestination,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToJudgeDashboard: () -> Unit,
    onNavigateToAdminDashboard: () -> Unit,
    onNavigateToCoordinatorDashboard: () -> Unit,
) {
    LaunchedEffect(destination) {
        when (destination) {
            is SplashDestination.Loading -> Unit
            is SplashDestination.Onboarding -> onNavigateToOnboarding()
            is SplashDestination.Login -> onNavigateToLogin()
            is SplashDestination.JudgeDashboard -> onNavigateToJudgeDashboard()
            is SplashDestination.AdminDashboard -> onNavigateToAdminDashboard()
            is SplashDestination.CoordinatorDashboard -> onNavigateToCoordinatorDashboard()
        }
    }

    SplashContent()
}