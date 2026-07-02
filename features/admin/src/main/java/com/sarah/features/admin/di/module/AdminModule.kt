package com.sarah.features.admin.di.module

import com.sarah.features.admin.navigation.AdminNavigationImpl
import com.sarah.navigation.AdminNavigation
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface AdminModule {

    @Binds
    fun bindAdminNavigation(
        adminNavigationImpl: AdminNavigationImpl
    ): AdminNavigation
}