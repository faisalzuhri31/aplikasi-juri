package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class AddCabangUseCase @Inject constructor(private val repository: CompetitionRepository) {
    suspend operator fun invoke(
        competitionId: String,
        name: String,
        order: Int
    ): AppResult<String> {
        if (name.isBlank()) return AppResult.Error.Validation(
            ValidationField.ADD_MOVEMENT,
            "Nama cabang tidak boleh kosong"
        )
        return repository.addCabang(competitionId, name.trim(), order)
    }
}