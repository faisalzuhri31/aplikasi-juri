package com.sarah.domain.usecase

import com.sarah.domain.repository.UserRepository
import javax.inject.Inject

class DeleteJudgeUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(uid: String, username: String) =
        repository.deleteJudge(uid, username)
}