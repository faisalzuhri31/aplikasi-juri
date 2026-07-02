package com.sarah.domain.usecase

import com.sarah.domain.repository.AuthRepository
import com.sarah.domain.model.User
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): User? = repository.getCurrentUser()
}