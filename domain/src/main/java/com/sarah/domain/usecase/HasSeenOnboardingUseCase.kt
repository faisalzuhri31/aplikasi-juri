package com.sarah.domain.usecase

import com.sarah.domain.repository.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HasSeenOnboardingUseCase @Inject constructor(
    private val repository: OnboardingRepository,
) {
    operator fun invoke(): Flow<Boolean> = repository.hasSeenOnboarding()
}