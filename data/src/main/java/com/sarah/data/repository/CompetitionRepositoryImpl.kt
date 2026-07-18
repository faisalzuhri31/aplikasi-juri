package com.sarah.data.repository

import com.sarah.data.source.FirebaseCompetitionDataSource
import com.sarah.domain.model.Competition
import com.sarah.domain.model.JudgingSession
import com.sarah.domain.model.Movement
import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompetitionRepositoryImpl @Inject constructor(
    private val dataSource: FirebaseCompetitionDataSource,
) : CompetitionRepository {

    override fun observeActiveCompetition(): Flow<Competition?> =
        dataSource.observeActiveCompetition()

    override fun observeJudgingSessions(competitionId: String): Flow<List<JudgingSession>> =
        dataSource.observeJudgingSessions(competitionId)

    override suspend fun addJudgingSession(
        competitionId: String,
        name: String,
        order: Int,
    ): AppResult<String> = dataSource.addJudgingSession(competitionId, name, order)

    override suspend fun deleteJudgingSession(
        competitionId: String,
        judgingSessionId: String,
    ): AppResult<String> = dataSource.deleteJudgingSession(competitionId, judgingSessionId)

    override fun observeMovements(
        competitionId: String,
        judgingSessionId: String,
    ): Flow<List<Movement>> = dataSource.observeMovements(competitionId, judgingSessionId)

    override suspend fun addMovement(
        competitionId: String,
        judgingSessionId: String,
        name: String,
        order: Int,
    ): AppResult<String> = dataSource.addMovement(competitionId, judgingSessionId, name, order)

    override suspend fun deleteMovement(
        competitionId: String,
        judgingSessionId: String,
        movementId: String,
    ): AppResult<String> = dataSource.deleteMovement(competitionId, judgingSessionId, movementId)
}