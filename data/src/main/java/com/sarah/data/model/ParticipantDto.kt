package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import java.util.Date

data class ParticipantDto(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val group: String = "",
    val order: Int = 0,
    @get:PropertyName("isPresent")
    @set:PropertyName("isPresent")
    var isPresent: Boolean = false,
    val sessionResults: Map<String, SessionResultDto> = emptyMap(),
    val overallFinalScore: Double = 0.0,
    val overallScoredJudgeCount: Int = 0,
    val createdAt: Date? = null,
)