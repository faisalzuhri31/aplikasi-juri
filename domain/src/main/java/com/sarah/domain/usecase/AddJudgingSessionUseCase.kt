package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class AddJudgingSessionUseCase @Inject constructor(
    private val repository: CompetitionRepository,
) {
    suspend operator fun invoke(competitionId: String, name: String, order: Int): AppResult<String> {
        if (name.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.ADD_MOVEMENT,
                message = "Nama sesi tidak boleh kosong"
            )
        return repository.addJudgingSession(competitionId, name.trim(), order)
    }
}