package com.sarah.domain.usecase

import com.sarah.domain.model.Score
import com.sarah.domain.repository.ParticipantRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class SaveScoreProgressUseCase @Inject constructor(
    private val repository: ParticipantRepository,
) {
    suspend operator fun invoke(
        competitionId: String,
        participantId: String,
        score: Score,
    ): AppResult<Unit> = repository.saveScoreProgress(competitionId, participantId, score)
}
