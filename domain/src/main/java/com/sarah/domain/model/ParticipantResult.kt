package com.sarah.domain.model

data class ParticipantResult(
    val participant: Participant,
    val scores: List<Score>,
    val finalScore: Double,
    val rankInGroup: Int,
)
