package com.sarah.domain.usecase

import com.sarah.domain.repository.AuthRepository
import com.sarah.domain.state.AuthState
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAuthStateUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    operator fun invoke(): Flow<AuthState> = repository.observeAuthState()
}