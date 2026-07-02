package com.sarah.domain.usecase

import com.sarah.domain.model.ParticipantResult
import com.sarah.domain.repository.ParticipantRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveResultsUseCase @Inject constructor(
    private val repository: ParticipantRepository,
) {
    operator fun invoke(competitionId: String): Flow<List<ParticipantResult>> =
        repository.observeResults(competitionId)
}