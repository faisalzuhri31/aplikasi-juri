package com.sarah.domain.repository

import com.sarah.domain.model.Cabang
import com.sarah.domain.model.Competition
import com.sarah.domain.model.Movement
import com.sarah.domain.model.Round
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

interface CompetitionRepository {
    fun observeActiveCompetition(): Flow<Competition?>
    fun observeCabang(competitionId: String): Flow<List<Cabang>>
    suspend fun addCabang(competitionId: String, name: String, order: Int): AppResult<String>
    suspend fun deleteCabang(competitionId: String, cabangId: String): AppResult<String>
    fun observeRounds(competitionId: String, cabangId: String): Flow<List<Round>>
    suspend fun addRound(
        competitionId: String,
        cabangId: String,
        name: String,
        order: Int
    ): AppResult<String>

    suspend fun deleteRound(
        competitionId: String,
        cabangId: String,
        roundId: String
    ): AppResult<String>

    fun observeMovements(
        competitionId: String,
        cabangId: String,
        roundId: String
    ): Flow<List<Movement>>

    suspend fun addMovement(
        competitionId: String,
        cabangId: String,
        roundId: String,
        name: String,
        order: Int,
        imageBase64: String? = null,
        adminNotes: String? = null,
    ): AppResult<String>

    suspend fun deleteMovement(
        competitionId: String,
        cabangId: String,
        roundId: String,
        movementId: String
    ): AppResult<String>

    suspend fun updateMovement(
        competitionId: String,
        cabangId: String,
        roundId: String,
        movement: Movement
    ): AppResult<String>
}