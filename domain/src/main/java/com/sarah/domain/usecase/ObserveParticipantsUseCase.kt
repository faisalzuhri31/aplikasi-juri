package com.sarah.domain.usecase

import com.sarah.domain.model.Participant
import com.sarah.domain.repository.ParticipantRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveParticipantsUseCase @Inject constructor(
    private val repository: ParticipantRepository,
) {
    operator fun invoke(competitionId: String): Flow<List<Participant>> =
        repository.observeParticipants(competitionId)
}