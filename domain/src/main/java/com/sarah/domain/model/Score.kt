package com.sarah.domain.model

data class Score(
    val judgeId: String,
    val judgeName: String,
    val judgeNumber: Int,
    val movements: Map<String, Int>,
    val totalError: Int,
    val isSubmitted: Boolean,
    val submittedAt: Long?,
)