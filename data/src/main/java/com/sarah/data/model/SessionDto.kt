package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class SessionDto(
    @DocumentId
    val id: String = "current",
    val phase: String = "group_selection",
    val activeGroup: String = "",
    val activeCabangId: String = "",
    val activeJudgingSessionId: String = "",
    val phaseSelections: Map<String, String> = emptyMap(),
    val assignedJudges: Map<String, String> = emptyMap(),
    val readyJudges: List<String> = emptyList(),
    val currentMovementIndex: Int = 0,
    val currentMovementId: String = "",
    val completedGroups: List<String> = emptyList(),
    val completedCabangByGroup: Map<String, List<String>> = emptyMap(),
    val completedRoundsByCabangGroup: Map<String, Map<String, List<String>>> = emptyMap(),
    val scoredJudgesCountPerMovement: Map<String, Int> = emptyMap()
)