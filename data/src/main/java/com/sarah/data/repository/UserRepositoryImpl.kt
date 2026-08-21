package com.sarah.data.repository

import com.sarah.data.source.FirebaseUserDataSource
import com.sarah.domain.model.User
import com.sarah.domain.repository.UserRepository
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val dataSource: FirebaseUserDataSource,
) : UserRepository {

    override fun observeJudges(): Flow<List<User>> =
        dataSource.observeJudges()

    override suspend fun getJudges(): List<User> =
        dataSource.getJudges()

    override suspend fun createJudge(
        username: String,
        email: String,
        password: String,
        displayName: String,
        judgeNumber: Int,
        expertise: String,
        photoBase64: String?,
    ): AppResult<User> =
        dataSource.createJudge(username, email, password, displayName, judgeNumber, expertise, photoBase64)

    override suspend fun updateJudge(
        uid: String,
        username: String,
        email: String,
        displayName: String,
        judgeNumber: Int,
        expertise: String,
        isActive: Boolean,
        photoBase64: String?,
    ): AppResult<String> =
        dataSource.updateJudge(uid, username, email, displayName, judgeNumber, expertise, isActive, photoBase64)

    override suspend fun updateJudgePassword(
        newPassword: String
    ): AppResult<String> = dataSource.updateJudgePassword(newPassword)

    override suspend fun deleteJudge(uid: String, username: String): AppResult<String> =
        dataSource.deleteJudge(uid, username)
}