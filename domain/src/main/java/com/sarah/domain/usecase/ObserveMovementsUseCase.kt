package com.sarah.domain.usecase

import com.sarah.domain.model.Movement
import com.sarah.domain.repository.CompetitionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMovementsUseCase @Inject constructor(
    private val repository: CompetitionRepository,
) {
    operator fun invoke(competitionId: String, judgingSessionId: String): Flow<List<Movement>> =
        repository.observeMovements(competitionId, judgingSessionId)
}