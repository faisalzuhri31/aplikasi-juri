package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.model.Movement
import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class UpdateMovementUseCase @Inject constructor(
    private val repository: CompetitionRepository,
) {
    suspend operator fun invoke(
        competitionId: String,
        cabangId: String,
        roundId: String,
        movement: Movement,
    ): AppResult<String> {
        if (movement.name.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.ADD_MOVEMENT,
                message = "Nama gerakan tidak boleh kosong"
            )
        return repository.updateMovement(competitionId, cabangId, roundId, movement)
    }
}
