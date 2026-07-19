package com.sarah.domain.usecase

import com.sarah.domain.repository.SessionRepository
import javax.inject.Inject

class SetCabangReadyUseCase @Inject constructor(private val repository: SessionRepository) {
    suspend operator fun invoke(competitionId: String, judgeUid: String, cabangId: String) =
        repository.setCabangReady(competitionId, judgeUid, cabangId)
}