package com.sarah.domain.model

data class Score(
    val judgeId: String,
    val judgeName: String,
    val judgeNumber: Int,
    val sessionId: String,
    val movements: Map<String, MovementScore>,
    val totalError: Int,
    val finalScore: Double,
    val isSubmitted: Boolean,
    val submittedAt: Long?,
    val groupId: String,
    val participantId: String,
    val competitionId: String,
)

data class MovementScore(
    val score: Int = 0,
    val note: String = "",
)