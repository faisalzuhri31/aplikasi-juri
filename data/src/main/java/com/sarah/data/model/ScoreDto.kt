package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class ScoreDto(
    @DocumentId
    val judgeId: String = "",
    val judgeName: String = "",
    val judgeNumber: Int = 0,
    val movements: Map<String, Int> = emptyMap(),
    val totalError: Int = 0,
    val isSubmitted: Boolean = false,
    val submittedAt: Date? = null,
)