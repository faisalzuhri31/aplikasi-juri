package com.sarah.domain.usecase

import com.sarah.domain.repository.SessionRepository
import javax.inject.Inject

class ResetScoringCounterUseCase @Inject constructor(
    private val repository: SessionRepository
) {
    suspend operator fun invoke(competitionId: String) =
        repository.resetScoringCounter(competitionId)
}
