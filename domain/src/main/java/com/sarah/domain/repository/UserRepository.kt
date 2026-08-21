package com.sarah.domain.repository

import com.sarah.domain.model.User
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeJudges(): Flow<List<User>>

    suspend fun getJudges(): List<User>

    suspend fun createJudge(
        username: String,
        email: String,
        password: String,
        displayName: String,
        judgeNumber: Int,
        expertise: String,
        photoBase64: String?,
    ): AppResult<User>

    suspend fun updateJudge(
        uid: String,
        username: String,
        email: String,
        displayName: String,
        judgeNumber: Int,
        expertise: String,
        isActive: Boolean,
        photoBase64: String?,
    ): AppResult<String>

    suspend fun updateJudgePassword(newPassword: String): AppResult<String>

    suspend fun deleteJudge(uid: String, username: String): AppResult<String>
}