package com.sarah.data.mapper

import com.sarah.data.model.ParticipantDto
import com.sarah.domain.model.Participant

fun ParticipantDto.toDomain(): Participant = Participant(
    id = id,
    name = name,
    group = group,
    order = order,
    isPresent = isPresent,
    finalScore = finalScore,
    scoredJudgeCount = scoredJudgeCount,
    createdAt = createdAt?.time ?: 0L,
)