package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class SessionDto(
    @DocumentId
    val id: String = "current",
    val phase: String = "session_selection",
    val activeJudgingSessionId: String = "",
    val activeGroup: String = "",
    val phaseSelections: Map<String, String> = emptyMap(),
    val completedJudgingSessionIds: List<String> = emptyList(),
    val completedGroupsInActiveSession: List<String> = emptyList(),
    val currentMovementIndex: Int = 0,
    val currentMovementId: String = "",
    val readyJudges: List<String> = emptyList(),
    val assignedJudges: Map<String, String> = emptyMap(),
)