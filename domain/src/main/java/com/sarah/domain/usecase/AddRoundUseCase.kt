package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class AddRoundUseCase @Inject constructor(private val repository: CompetitionRepository) {
    suspend operator fun invoke(
        competitionId: String,
        cabangId: String,
        name: String,
        order: Int
    ): AppResult<String> {
        if (name.isBlank()) return AppResult.Error.Validation(
            ValidationField.ADD_MOVEMENT,
            "Nama sesi tidak boleh kosong"
        )
        return repository.addRound(competitionId, cabangId, name.trim(), order)
    }
}