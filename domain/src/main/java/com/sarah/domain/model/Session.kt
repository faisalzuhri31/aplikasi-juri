package com.sarah.domain.model

import com.sarah.domain.enum.SessionPhase

data class Session(
    val currentMovementIndex: Int,
    val currentMovementId: String,
    val phase: SessionPhase,
    val activeJudgingSessionId: String,
    val activeGroup: String,
    val phaseSelections: Map<String, String>,
    val completedJudgingSessionIds: List<String>,
    val completedGroupsInActiveSession: List<String>,
    val readyJudges: List<String>,
    val assignedJudges: Map<String, String>,
)