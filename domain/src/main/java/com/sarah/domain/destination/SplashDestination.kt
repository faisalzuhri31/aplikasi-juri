package com.sarah.domain.destination

sealed class SplashDestination {
    data object Loading : SplashDestination()
    data object Onboarding : SplashDestination()
    data object Login : SplashDestination()
    data object JudgeDashboard : SplashDestination()
    data object AdminDashboard : SplashDestination()
    data object CoordinatorDashboard : SplashDestination()
}