package com.sarah.features.coordinator.screen.profile

data class ProfileUiState(
    val displayName: String = "",
    val role: String = "",
    val email: String = "",
    val username: String = "",
    val isActive: Boolean = false,
)
