package com.sarah.features.judge.profile

data class ProfileJudgeUiState(
    val displayName: String = "",
    val role: String = "",
    val email: String = "",
    val username: String = "",
    val isActive: Boolean = false,
    val judgeNumber: Int = 0,
    val expertise: String = "",
    val photoBase64: String? = null
)