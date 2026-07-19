package com.sarah.domain.usecase

import com.sarah.domain.repository.SessionRepository
import javax.inject.Inject

class CompleteAndCascadeUseCase @Inject constructor(private val repository: SessionRepository) {
    suspend operator fun invoke(
        competitionId: String, group: String, cabangId: String, roundId: String,
        allRoundIdsInCabang: List<String>, allCabangIds: List<String>,
    ) = repository.completeAndCascade(
        competitionId,
        group,
        cabangId,
        roundId,
        allRoundIdsInCabang,
        allCabangIds
    )
}