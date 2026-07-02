package com.sarah.data.repository

import com.sarah.data.local.OnboardingDataStore
import com.sarah.domain.repository.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OnboardingRepositoryImpl @Inject constructor(
    private val dataStore: OnboardingDataStore,
) : OnboardingRepository {

    override fun hasSeenOnboarding(): Flow<Boolean> =
        dataStore.hasSeenOnboarding()

    override suspend fun setOnboardingComplete() =
        dataStore.setOnboardingComplete()
}