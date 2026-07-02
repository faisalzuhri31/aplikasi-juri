package com.sarah.data.model

import com.google.firebase.firestore.DocumentId

data class UserDto(
    @DocumentId
    val uid: String = "",
    val email: String = "",
    val username: String = "",
    val displayName: String = "",
    val role: String = "judge",
    val isActive: Boolean = true,
    val judgeNumber: Int = 0,
    val expertise: String = "",
)
