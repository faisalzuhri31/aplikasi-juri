package com.sarah.domain.usecase

import com.sarah.domain.repository.ParticipantRepository
import javax.inject.Inject

class DeleteParticipantUseCase @Inject constructor(
    private val repository: ParticipantRepository
) {
    suspend operator fun invoke(competitionId: String, participantId: String) =
        repository.deleteParticipant(competitionId, participantId)
}