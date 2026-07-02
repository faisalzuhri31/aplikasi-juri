package com.sarah.features.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.state.AuthState
import com.sarah.domain.destination.SplashDestination
import com.sarah.domain.enum.UserRole
import com.sarah.domain.usecase.HasSeenOnboardingUseCase
import com.sarah.domain.usecase.ObserveAuthStateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    observeAuthState: ObserveAuthStateUseCase,
    hasSeenOnboarding: HasSeenOnboardingUseCase,
) : ViewModel() {
    val destination: StateFlow<SplashDestination> =
        combine(
            hasSeenOnboarding(),
            observeAuthState(),
        ) { seen, authState ->
            when {
                !seen -> SplashDestination.Onboarding

                authState is AuthState.Loading -> SplashDestination.Loading

                authState is AuthState.Unauthenticated -> SplashDestination.Login

                authState is AuthState.Authenticated -> when (authState.user.role) {
                    UserRole.ADMIN -> SplashDestination.AdminDashboard
                    UserRole.JUDGE -> SplashDestination.JudgeDashboard
                    UserRole.COORDINATOR -> SplashDestination.CoordinatorDashboard
                }

                else -> SplashDestination.Login
            }
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SplashDestination.Loading,
            )
}