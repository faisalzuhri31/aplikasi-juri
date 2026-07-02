package com.sarah.data.di.module

import com.sarah.data.repository.AuthRepositoryImpl
import com.sarah.data.repository.CompetitionRepositoryImpl
import com.sarah.data.repository.OnboardingRepositoryImpl
import com.sarah.data.repository.ParticipantRepositoryImpl
import com.sarah.data.repository.SessionRepositoryImpl
import com.sarah.data.repository.UserRepositoryImpl
import com.sarah.domain.repository.AuthRepository
import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.repository.OnboardingRepository
import com.sarah.domain.repository.ParticipantRepository
import com.sarah.domain.repository.SessionRepository
import com.sarah.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    @Singleton
    fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    fun bindOnboardingRepository(impl: OnboardingRepositoryImpl): OnboardingRepository

    @Binds
    @Singleton
    fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    fun bindCompetitionRepository(impl: CompetitionRepositoryImpl): CompetitionRepository

    @Binds
    @Singleton
    fun bindParticipantRepository(impl: ParticipantRepositoryImpl): ParticipantRepository

    @Binds
    @Singleton
    fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository
}