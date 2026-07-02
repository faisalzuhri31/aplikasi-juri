package com.sarah.features.admin.profile

data class ProfileUiState(
    val displayName: String = "",
    val role: String = "",
    val email: String = "",
    val username: String = "",
    val isActive: Boolean = false,
    val judgeNumber: Int = 0,
    val expertise: String = ""
)