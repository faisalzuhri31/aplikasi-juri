package com.sarah.domain.usecase

import com.sarah.domain.repository.CompetitionRepository
import javax.inject.Inject

class ObserveCabangUseCase @Inject constructor(private val repository: CompetitionRepository) {
    operator fun invoke(competitionId: String) = repository.observeCabang(competitionId)
}