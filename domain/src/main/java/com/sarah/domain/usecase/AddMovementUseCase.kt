package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class AddMovementUseCase @Inject constructor(
    private val repository: CompetitionRepository,
) {
    suspend operator fun invoke(
        competitionId: String,
        cabangId: String,
        roundId: String,
        name: String,
        order: Int,
        imageBase64: String? = null,
        adminNotes: String? = null,
    ): AppResult<String> {
        if (name.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.ADD_MOVEMENT,
                message = "Nama gerakan tidak boleh kosong"
            )
        return repository.addMovement(competitionId, cabangId, roundId, name.trim(), order, imageBase64, adminNotes)
    }
}