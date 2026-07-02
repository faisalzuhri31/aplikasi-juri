package com.sarah.domain.model

data class Participant(
    val id: String = "",
    val name: String = "",
    val group: String = "",
    val order: Int = 0,
    val isPresent: Boolean = false,
    val finalScore: Double = 0.0,
    val scoredJudgeCount: Int = 0,
    val createdAt: Long = 0,
)