package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.repository.ParticipantRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class AddParticipantUseCase @Inject constructor(
    private val repository: ParticipantRepository,
) {
    suspend operator fun invoke(
        competitionId: String,
        name: String,
        group: String,
        order: Int,
    ): AppResult<String> {
        if (name.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.ADD_PARTICIPANT,
                message = "Nama peserta tidak boleh kosong"
            )
        if (group.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.ADD_PARTICIPANT,
                message = "Kelompok tidak boleh kosong"
            )

        return repository.addParticipant(competitionId, name.trim(), group.trim(), order)
    }
}