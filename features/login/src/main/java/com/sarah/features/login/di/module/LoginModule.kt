package com.sarah.features.login.di.module

import com.sarah.features.login.navigation.LoginNavigationImpl
import com.sarah.navigation.LoginNavigation
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface LoginModule {

    @Binds
    fun bindLoginNavigation(
        loginNavigationImpl: LoginNavigationImpl
    ): LoginNavigation
}