package com.sarah.domain.usecase

import com.sarah.domain.repository.OnboardingRepository
import javax.inject.Inject

class SetOnboardingCompleteUseCase @Inject constructor(
    private val repository: OnboardingRepository,
) {
    suspend operator fun invoke() = repository.setOnboardingComplete()
}