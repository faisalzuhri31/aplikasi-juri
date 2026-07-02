package com.sarah.features.judge.di.module

import com.sarah.features.judge.navigation.JudgeNavigationImpl
import com.sarah.navigation.JudgeNavigation
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface JudgeModule {

    @Binds
    fun bindJudgeNavigation(
        judgeNavigationImpl: JudgeNavigationImpl
    ): JudgeNavigation

}