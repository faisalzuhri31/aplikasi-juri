package com.sarah.domain.usecase

import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class DeleteJudgingSessionUseCase @Inject constructor(
    private val repository: CompetitionRepository,
) {
    suspend operator fun invoke(competitionId: String, judgingSessionId: String): AppResult<String> =
        repository.deleteJudgingSession(competitionId, judgingSessionId)
}
