package com.sarah.data.mapper

import com.sarah.data.model.ParticipantDto
import com.sarah.domain.model.Participant
import com.sarah.domain.model.SessionResult

fun ParticipantDto.toDomain(): Participant = Participant(
    id = id,
    name = name,
    group = group,
    order = order,
    isPresent = isPresent,
    sessionResults = sessionResults.mapValues {
        SessionResult(
            finalScore = it.value.finalScore,
            scoredJudgeCount = it.value.scoredJudgeCount
        )
    },
    overallFinalScore = overallFinalScore,
    overallScoredJudgeCount = overallScoredJudgeCount,
    createdAt = createdAt?.time ?: 0L,
)