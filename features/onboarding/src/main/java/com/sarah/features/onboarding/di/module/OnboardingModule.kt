package com.sarah.features.onboarding.di.module

import com.sarah.features.onboarding.navigation.OnboardingNavigationImpl
import com.sarah.navigation.OnboardingNavigation
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface OnboardingModule {

    @Binds
    fun bindOnboardingNavigation(
        onboardingNavigationImpl: OnboardingNavigationImpl
    ): OnboardingNavigation
}