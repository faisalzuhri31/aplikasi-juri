package com.sarah.features.coordinator.screen.profile

sealed class CoordinatorProfileEvent {
    data object OnLogoutClick : CoordinatorProfileEvent()
}
