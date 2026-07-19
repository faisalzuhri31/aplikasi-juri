package com.sarah.domain.usecase

import com.sarah.domain.model.Score
import com.sarah.domain.repository.ParticipantRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMyScoresUseCase @Inject constructor(
    private val repository: ParticipantRepository,
) {
    operator fun invoke(judgeId: String): Flow<List<Score>> = repository.observeMySubmittedScores(judgeId)
}
