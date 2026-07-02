package com.sarah.features.coordinator.screen.profile

sealed interface CoordinatorProfileEffect {
    data object NavigateToLogin : CoordinatorProfileEffect
}