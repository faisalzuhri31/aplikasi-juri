package com.sarah.domain.usecase

import com.sarah.domain.model.Session
import com.sarah.domain.repository.SessionRepository
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSessionUseCase @Inject constructor(
    private val repository: SessionRepository,
) {
    operator fun invoke(competitionId: String): Flow<Session?> =
        repository.observeSession(competitionId)
}

class SetGroupReadyUseCase @Inject constructor(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke(
        competitionId : String,
        judgeUid      : String,
        group         : String,
    ): AppResult<Unit> = repository.setGroupReady(competitionId, judgeUid, group)
}

class ClaimParticipantUseCase @Inject constructor(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke(
        competitionId : String,
        judgeUid      : String,
        participantId : String,
    ): AppResult<Unit> = repository.claimParticipant(competitionId, judgeUid, participantId)
}

class SetMovementReadyUseCase @Inject constructor(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke(
        competitionId : String,
        judgeUid      : String,
    ): AppResult<Unit> = repository.setMovementReady(competitionId, judgeUid)
}

class NextMovementUseCase @Inject constructor(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke(
        competitionId : String,
        movementId    : String,
        movementIndex : Int,
    ): AppResult<Unit> = repository.nextMovement(competitionId, movementId, movementIndex)
}

class ResetSessionUseCase @Inject constructor(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke(competitionId: String): AppResult<Unit> =
        repository.resetSession(competitionId)
}