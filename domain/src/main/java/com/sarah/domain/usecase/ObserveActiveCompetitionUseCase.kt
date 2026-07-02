package com.sarah.domain.usecase

import com.sarah.domain.model.Competition
import com.sarah.domain.repository.CompetitionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveActiveCompetitionUseCase @Inject constructor(
    private val repository: CompetitionRepository,
) {
    operator fun invoke(): Flow<Competition?> = repository.observeActiveCompetition()
}