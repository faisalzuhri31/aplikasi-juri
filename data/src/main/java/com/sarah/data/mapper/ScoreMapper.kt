package com.sarah.data.mapper

import com.sarah.data.model.ScoreDto
import com.sarah.domain.model.Score

fun ScoreDto.toDomain(): Score = Score(
    judgeId = judgeId,
    judgeName = judgeName,
    judgeNumber = judgeNumber,
    movements = movements,
    totalError = totalError,
    isSubmitted = isSubmitted,
    submittedAt = submittedAt?.time,
)

fun Score.toDto(): ScoreDto = ScoreDto(
    judgeId = judgeId,
    judgeName = judgeName,
    judgeNumber = judgeNumber,
    movements = movements,
    totalError = totalError,
    isSubmitted = isSubmitted,
)