package com.sarah.data.mapper

import com.sarah.data.model.MovementScoreDto
import com.sarah.data.model.ScoreDto
import com.sarah.domain.model.MovementScore
import com.sarah.domain.model.Score

fun ScoreDto.toDomain(): Score = Score(
    judgeId = judgeId,
    judgeName = judgeName,
    judgeNumber = judgeNumber,
    sessionId = sessionId,
    movements = movements.mapValues { (_, v) -> MovementScore(score = v.score, note = v.note) },
    totalError = totalError,
    finalScore = finalScore,
    isSubmitted = isSubmitted,
    submittedAt = submittedAt?.time,
    groupId = groupId,
    participantId = participantId,
    competitionId = competitionId,
)

fun Score.toDto(): ScoreDto = ScoreDto(
    judgeId = judgeId,
    judgeName = judgeName,
    judgeNumber = judgeNumber,
    sessionId = sessionId,
    movements = movements.mapValues { (_, v) -> MovementScoreDto(score = v.score, note = v.note) },
    totalError = totalError,
    finalScore = finalScore,
    isSubmitted = isSubmitted,
    groupId = groupId,
    participantId = participantId,
    competitionId = competitionId,
)

fun documentIdFor(judgeId: String, sessionId: String): String = "${judgeId}_$sessionId"