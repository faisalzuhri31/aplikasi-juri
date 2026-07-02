package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class SessionDto(
    @DocumentId
    val id: String = "current",
    val phase: String = "group_selection",
    val activeGroup: String = "",
    val currentMovementIndex: Int = 0,
    val currentMovementId: String = "",
    val timerStartedAt: Date? = null,
    val timerDurationSeconds: Int = 30,
    val readyJudges: List<String> = emptyList(),
    val assignedJudges: Map<String, String> = emptyMap(),
)