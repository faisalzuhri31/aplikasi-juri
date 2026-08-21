package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class UserDto(
    @DocumentId
    val uid: String = "",
    val email: String = "",
    val username: String = "",
    val displayName: String = "",
    val role: String = "judge",
    @get:PropertyName("isActive")
    @set:PropertyName("isActive")
    var isActive: Boolean = true,
    val judgeNumber: Int = 0,
    val expertise: String = "",
    val photoBase64: String? = null,
)
