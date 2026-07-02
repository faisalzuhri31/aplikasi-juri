package com.sarah.domain.model

import com.sarah.domain.enum.SessionPhase

data class Session(
    val currentMovementIndex: Int,
    val currentMovementId: String,
    val timerStartedAt: Long,
    val timerDurationSeconds: Int,
    val phase: SessionPhase,
    val activeGroup: String,
    val readyJudges: List<String>,
    val assignedJudges: Map<String, String>,
)