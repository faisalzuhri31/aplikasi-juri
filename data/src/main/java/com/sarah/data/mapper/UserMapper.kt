package com.sarah.data.mapper

import com.sarah.data.model.UserDto
import com.sarah.domain.model.User
import com.sarah.domain.enum.UserRole

fun UserDto.toDomain(): User = User(
    uid         = uid,
    email       = email,
    username    = username,
    displayName = displayName.ifBlank { username },
    role        = when (role.lowercase()) {
        "admin"       -> UserRole.ADMIN
        "coordinator" -> UserRole.COORDINATOR
        else          -> UserRole.JUDGE
    },
    isActive    = isActive,
    judgeNumber = judgeNumber,
    expertise   = expertise,
    photoBase64 = photoBase64
)

fun User.toDto(): UserDto = UserDto(
    uid = uid,
    email = email,
    username = username,
    displayName = displayName,
    role = when (role) {
        UserRole.ADMIN -> "admin"
        UserRole.COORDINATOR -> "coordinator"
        UserRole.JUDGE -> "judge"
    },
    isActive = isActive,
    judgeNumber = judgeNumber,
    expertise = expertise,
    photoBase64 = photoBase64
)
