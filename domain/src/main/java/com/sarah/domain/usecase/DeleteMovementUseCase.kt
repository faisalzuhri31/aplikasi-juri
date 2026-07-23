package com.sarah.domain.usecase

import com.sarah.domain.repository.CompetitionRepository
import javax.inject.Inject

class DeleteMovementUseCase @Inject constructor(private val repository: CompetitionRepository) {
    suspend operator fun invoke(
        competitionId: String,
        cabangId: String,
        roundId: String,
        movementId: String
    ) = repository.deleteMovement(competitionId, cabangId, roundId, movementId)
}