package com.sarah.domain.repository

import com.sarah.domain.model.Competition
import com.sarah.domain.model.Movement
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

interface CompetitionRepository {
    fun observeActiveCompetition(): Flow<Competition?>

    fun observeMovements(competitionId: String): Flow<List<Movement>>

    suspend fun addMovement(competitionId: String, name: String, order: Int): AppResult<String>

    suspend fun deleteMovement(competitionId: String, movementId: String): AppResult<String>
}