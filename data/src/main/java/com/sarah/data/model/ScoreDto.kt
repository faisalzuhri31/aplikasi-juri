package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import java.util.Date

data class ScoreDto(
    @DocumentId
    val id: String = "",
    val judgeId: String = "",
    val judgeName: String = "",
    val judgeNumber: Int = 0,
    val sessionId: String = "",
    val movements: Map<String, MovementScoreDto> = emptyMap(),
    val totalError: Int = 0,
    val finalScore: Double = 0.0,
    @get:PropertyName("isSubmitted")
    @set:PropertyName("isSubmitted")
    var isSubmitted: Boolean = false,
    val submittedAt: Date? = null,
    val groupId: String = "",
    val participantId: String = "",
    val competitionId: String = "",
)

data class MovementScoreDto(
    val score: Int = 0,
    val note: String = "",
)