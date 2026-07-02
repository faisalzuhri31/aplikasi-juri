package com.sarah.features.coordinator.di.module

import com.sarah.features.coordinator.navigation.CoordinatorNavigationImpl
import com.sarah.navigation.CoordinatorNavigation
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface CoordinatorModule {

    @Binds
    fun bindCoordinatorNavigation(
        coordinatorNavigationImpl: CoordinatorNavigationImpl
    ): CoordinatorNavigation
}