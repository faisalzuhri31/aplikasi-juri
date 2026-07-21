package com.sarah.domain.model

import com.sarah.domain.enum.SessionPhase

data class Session(
    val phase: SessionPhase,
    val activeGroup: String,
    val activeCabangId: String,
    val activeJudgingSessionId: String,
    val phaseSelections: Map<String, String>,
    val assignedJudges: Map<String, String>,
    val readyJudges: List<String>,
    val currentMovementIndex: Int,
    val currentMovementId: String,
    val completedGroups: List<String>,
    val completedCabangByGroup: Map<String, List<String>>,
    val completedRoundsByCabangGroup: Map<String, Map<String, List<String>>>,
    val scoredJudgesCountPerMovement: Map<String, Int> = emptyMap()
)