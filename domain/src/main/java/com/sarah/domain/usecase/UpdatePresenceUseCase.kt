package com.sarah.domain.usecase

import com.sarah.domain.repository.ParticipantRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class UpdatePresenceUseCase @Inject constructor(
    private val repository: ParticipantRepository,
) {
    suspend operator fun invoke(
        competitionId: String,
        participantId: String,
        isPresent: Boolean,
    ): AppResult<String> = repository.updatePresence(competitionId, participantId, isPresent)
}