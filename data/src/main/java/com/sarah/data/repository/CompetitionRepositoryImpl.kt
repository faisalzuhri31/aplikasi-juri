package com.sarah.data.repository

import com.sarah.data.source.FirebaseCompetitionDataSource
import com.sarah.domain.model.Competition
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

    override fun observeMovements(competitionId: String): Flow<List<Movement>> =
        dataSource.observeMovements(competitionId)

    override suspend fun addMovement(
        competitionId: String,
        name: String,
        order: Int,
    ): AppResult<String> = dataSource.addMovement(competitionId, name, order)

    override suspend fun deleteMovement(
        competitionId: String,
        movementId: String,
    ): AppResult<String> = dataSource.deleteMovement(competitionId, movementId)
}