package com.sarah.domain.usecase

import com.sarah.domain.repository.SessionRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class SetSessionReadyUseCase @Inject constructor(private val repository: SessionRepository) {
    suspend operator fun invoke(competitionId: String, judgeUid: String, roundId: String) =
        repository.setSessionReady(competitionId, judgeUid, roundId)
}