package com.sarah.data.repository

import com.sarah.data.source.FirebaseCompetitionDataSource
import com.sarah.domain.repository.CompetitionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompetitionRepositoryImpl @Inject constructor(
    private val dataSource: FirebaseCompetitionDataSource,
) : CompetitionRepository {
    override fun observeActiveCompetition() = dataSource.observeActiveCompetition()
    override fun observeCabang(competitionId: String) = dataSource.observeCabang(competitionId)
    override suspend fun addCabang(competitionId: String, name: String, order: Int) =
        dataSource.addCabang(competitionId, name, order)

    override suspend fun deleteCabang(competitionId: String, cabangId: String) =
        dataSource.deleteCabang(competitionId, cabangId)

    override fun observeRounds(competitionId: String, cabangId: String) =
        dataSource.observeRounds(competitionId, cabangId)

    override suspend fun addRound(
        competitionId: String,
        cabangId: String,
        name: String,
        order: Int
    ) =
        dataSource.addRound(competitionId, cabangId, name, order)

    override suspend fun deleteRound(competitionId: String, cabangId: String, roundId: String) =
        dataSource.deleteRound(competitionId, cabangId, roundId)

    override fun observeMovements(competitionId: String, cabangId: String, roundId: String) =
        dataSource.observeMovements(competitionId, cabangId, roundId)

    override suspend fun addMovement(
        competitionId: String,
        cabangId: String,
        roundId: String,
        name: String,
        order: Int,
        imageBase64: String?,
        adminNotes: String?
    ) =
        dataSource.addMovement(competitionId, cabangId, roundId, name, order, imageBase64, adminNotes)

    override suspend fun deleteMovement(
        competitionId: String,
        cabangId: String,
        roundId: String,
        movementId: String
    ) =
        dataSource.deleteMovement(competitionId, cabangId, roundId, movementId)

    override suspend fun updateMovement(
        competitionId: String,
        cabangId: String,
        roundId: String,
        movement: com.sarah.domain.model.Movement
    ) = dataSource.updateMovement(competitionId, cabangId, roundId, movement)
}