package com.sarah.domain.model

import com.sarah.domain.enum.UserRole

data class User(
    val uid: String,
    val email: String,
    val username: String,
    val displayName: String,
    val role: UserRole,
    val isActive: Boolean = true,
    val judgeNumber: Int = 0,
    val expertise: String = "",
    val photoBase64: String? = null,
)