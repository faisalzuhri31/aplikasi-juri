package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.model.Score
import com.sarah.domain.repository.ParticipantRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class SubmitScoreUseCase @Inject constructor(
    private val repository: ParticipantRepository,
) {
    suspend operator fun invoke(
        competitionId: String,
        participantId: String,
        score: Score,
    ): AppResult<String> {
        val invalidMovement = score.movements.entries.find { (_, value) ->
            value % 4 != 0 || value !in 0..32
        }
        if (invalidMovement != null)
            return AppResult.Error.Validation(
                field = ValidationField.SUBMIT_SCORE,
                message = "Nilai harus kelipatan 4 dan maksimal 32"
            )

        return repository.submitScore(competitionId, participantId, score)
    }
}