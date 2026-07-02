package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class ParticipantDto(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val group: String = "",
    val order: Int = 0,
    val isPresent: Boolean = false,
    val finalScore: Double = 0.0,
    val scoredJudgeCount: Int = 0,
    val createdAt: Date? = null,
)