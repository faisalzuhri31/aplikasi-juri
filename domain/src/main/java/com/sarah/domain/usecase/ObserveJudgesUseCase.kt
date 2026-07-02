package com.sarah.domain.usecase

import com.sarah.domain.model.User
import com.sarah.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveJudgesUseCase @Inject constructor(
    private val repository: UserRepository,
) {
    operator fun invoke(): Flow<List<User>> = repository.observeJudges()
}