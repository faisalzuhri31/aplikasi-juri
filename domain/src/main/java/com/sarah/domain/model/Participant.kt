package com.sarah.domain.model

data class Participant(
    val id: String = "",
    val name: String = "",
    val group: String = "",
    val order: Int = 0,
    val isPresent: Boolean = false,
    val sessionResults: Map<String, SessionResult> = emptyMap(),
    val overallFinalScore: Double = 0.0,
    val overallScoredJudgeCount: Int = 0,
    val createdAt: Long = 0,
)