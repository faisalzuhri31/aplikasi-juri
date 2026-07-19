package com.sarah.domain.usecase

import com.sarah.domain.repository.CompetitionRepository
import javax.inject.Inject

class DeleteCabangUseCase @Inject constructor(private val repository: CompetitionRepository) {
    suspend operator fun invoke(competitionId: String, cabangId: String) =
        repository.deleteCabang(competitionId, cabangId)
}