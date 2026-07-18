package com.sarah.domain.repository

import com.sarah.domain.model.Competition
import com.sarah.domain.model.JudgingSession
import com.sarah.domain.model.Movement
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

interface CompetitionRepository {
    fun observeActiveCompetition(): Flow<Competition?>

    fun observeJudgingSessions(competitionId: String): Flow<List<JudgingSession>>

    suspend fun addJudgingSession(competitionId: String, name: String, order: Int): AppResult<String>

    suspend fun deleteJudgingSession(competitionId: String, judgingSessionId: String): AppResult<String>

    fun observeMovements(competitionId: String, judgingSessionId: String): Flow<List<Movement>>

    suspend fun addMovement(competitionId: String, judgingSessionId: String, name: String, order: Int): AppResult<String>

    suspend fun deleteMovement(competitionId: String, judgingSessionId: String, movementId: String): AppResult<String>
}