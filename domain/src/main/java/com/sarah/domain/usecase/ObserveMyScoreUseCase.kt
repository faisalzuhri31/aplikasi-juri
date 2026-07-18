package com.sarah.domain.usecase

import com.sarah.domain.model.Score
import com.sarah.domain.repository.ParticipantRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMyScoreUseCase @Inject constructor(
    private val repository: ParticipantRepository,
) {
    operator fun invoke(
        competitionId: String,
        participantId: String,
        judgeUid: String,
        sessionId: String,
    ): Flow<Score?> = repository.observeMyScore(competitionId, participantId, judgeUid, sessionId)
}

class ObserveAllScoresUseCase @Inject constructor(
    private val repository: ParticipantRepository,
) {
    operator fun invoke(
        competitionId: String,
        participantId: String,
        sessionId: String,
    ): Flow<List<Score>> = repository.observeAllScores(competitionId, participantId, sessionId)
}