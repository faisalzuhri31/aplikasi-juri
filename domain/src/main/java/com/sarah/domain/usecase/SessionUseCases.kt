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

class ClaimParticipantUseCase @Inject constructor(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke(
        competitionId: String,
        judgeUid: String,
        participantId: String,
    ): AppResult<Unit> = repository.claimParticipant(competitionId, judgeUid, participantId)
}