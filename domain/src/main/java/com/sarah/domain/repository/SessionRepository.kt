package com.sarah.domain.repository

import com.sarah.domain.model.Session
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSession(competitionId: String): Flow<Session?>

    suspend fun setGroupReady(
        competitionId: String,
        judgeUid: String,
        group: String,
    ): AppResult<Unit>

    suspend fun claimParticipant(
        competitionId: String,
        judgeUid: String,
        participantId: String,
    ): AppResult<Unit>

    suspend fun setMovementReady(
        competitionId: String,
        judgeUid: String,
    ): AppResult<Unit>

    suspend fun nextMovement(
        competitionId: String,
        movementId: String,
        movementIndex: Int,
    ): AppResult<Unit>

    suspend fun resetSession(
        competitionId: String,
    ): AppResult<Unit>
}