package com.sarah.domain.usecase

import com.sarah.domain.model.JudgingSession
import com.sarah.domain.repository.CompetitionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveJudgingSessionsUseCase @Inject constructor(
    private val repository: CompetitionRepository,
) {
    operator fun invoke(competitionId: String): Flow<List<JudgingSession>> =
        repository.observeJudgingSessions(competitionId)
}
