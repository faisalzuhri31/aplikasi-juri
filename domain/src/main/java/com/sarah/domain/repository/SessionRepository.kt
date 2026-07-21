package com.sarah.domain.repository

import com.sarah.domain.model.Session
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSession(competitionId: String): Flow<Session?>
    suspend fun setGroupReady(
        competitionId: String,
        judgeUid: String,
        group: String
    ): AppResult<Unit>

    suspend fun setCabangReady(
        competitionId: String,
        judgeUid: String,
        cabangId: String
    ): AppResult<Unit>

    suspend fun setSessionReady(
        competitionId: String,
        judgeUid: String,
        roundId: String
    ): AppResult<Unit>

    suspend fun claimParticipant(
        competitionId: String,
        judgeUid: String,
        participantId: String
    ): AppResult<Unit>

    suspend fun setMovementReady(competitionId: String, judgeUid: String): AppResult<Unit>
    suspend fun nextMovement(
        competitionId: String,
        movementId: String,
        movementIndex: Int
    ): AppResult<Unit>

    suspend fun resetScoringCounter(competitionId: String): AppResult<Unit>

    suspend fun completeAndCascade(
        competitionId: String,
        group: String,
        cabangId: String,
        roundId: String,
        allRoundIdsInCabang: List<String>,
        allCabangIds: List<String>,
    ): AppResult<Unit>
}