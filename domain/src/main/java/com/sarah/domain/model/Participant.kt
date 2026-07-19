package com.sarah.domain.model

data class Participant(
    val id: String = "",
    val name: String = "",
    val group: String = "",
    val order: Int = 0,
    val isPresent: Boolean = false,
    val scoredJudgeCount: Int = 0,
    val createdAt: Long = 0,
)