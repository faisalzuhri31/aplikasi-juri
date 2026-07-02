package com.sarah.data.repository

import com.sarah.data.source.FirebaseAuthDataSource
import com.sarah.domain.repository.AuthRepository
import com.sarah.domain.result.AppResult
import com.sarah.domain.state.AuthState
import com.sarah.domain.model.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: FirebaseAuthDataSource,
) : AuthRepository {

    override fun observeAuthState(): Flow<AuthState> =
        remoteDataSource.observeAuthState()

    override suspend fun signIn(username: String, password: String): AppResult<User> =
        remoteDataSource.signIn(username = username, password = password)

    override suspend fun signOut() =
        remoteDataSource.signOut()

    override suspend fun getCurrentUser(): User? =
        remoteDataSource.getCurrentUser()
}