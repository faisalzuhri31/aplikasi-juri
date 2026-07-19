package com.sarah.domain.usecase

import com.sarah.domain.repository.CompetitionRepository
import javax.inject.Inject

class ObserveRoundsUseCase @Inject constructor(private val repository: CompetitionRepository) {
    operator fun invoke(competitionId: String, cabangId: String) = repository.observeRounds(competitionId, cabangId)
}