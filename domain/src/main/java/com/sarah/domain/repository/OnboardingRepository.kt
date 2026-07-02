package com.sarah.domain.repository

import kotlinx.coroutines.flow.Flow

interface OnboardingRepository {
    fun hasSeenOnboarding(): Flow<Boolean>

    suspend fun setOnboardingComplete()
}