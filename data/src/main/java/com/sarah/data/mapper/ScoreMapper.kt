package com.sarah.data.mapper

import com.sarah.data.model.ScoreDto
import com.sarah.domain.model.Score

fun ScoreDto.toDomain(): Score = Score(
    judgeId = judgeId,
    judgeName = judgeName,
    judgeNumber = judgeNumber,
    sessionId = sessionId,
    movements = movements,
    totalError = totalError,
    finalScore = finalScore,
    isSubmitted = isSubmitted,
    submittedAt = submittedAt?.time,
    groupId = groupId,
    participantId = participantId,
    competitionId = competitionId,
    notes = notes,
)

fun Score.toDto(): ScoreDto = ScoreDto(
    judgeId = judgeId,
    judgeName = judgeName,
    judgeNumber = judgeNumber,
    sessionId = sessionId,
    movements = movements,
    totalError = totalError,
    finalScore = finalScore,
    isSubmitted = isSubmitted,
    groupId = groupId,
    participantId = participantId,
    competitionId = competitionId,
    notes = notes,
)

fun documentIdFor(judgeId: String, sessionId: String): String = "${judgeId}_$sessionId"