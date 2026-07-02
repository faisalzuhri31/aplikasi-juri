package com.sarah.domain.repository

import com.sarah.domain.result.AppResult
import com.sarah.domain.state.AuthState
import com.sarah.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeAuthState(): Flow<AuthState>

    suspend fun signIn(username: String, password: String): AppResult<User>

    suspend fun signOut()

    suspend fun getCurrentUser(): User?
}