package com.sarah.domain.model

data class CompetitionStatistics(
    val branchStats: List<BranchStatistics>,
    val allAroundStats: AllAroundStatistics
)

data class BranchStatistics(
    val cabangId: String,
    val cabangName: String,
    val results: List<ParticipantBranchResult>
)

data class ParticipantBranchResult(
    val participant: Participant,
    val finalScore: Double,
    val rank: Int,
    val roundResults: List<RoundResult>
)

data class RoundResult(
    val roundId: String,
    val roundName: String,
    val score: Double,
    val judgeErrors: List<Int> // Trimmed judge errors used for average
)

data class AllAroundStatistics(
    val results: List<ParticipantAllAroundResult>
)

data class ParticipantAllAroundResult(
    val participant: Participant,
    val totalScore: Double,
    val rank: Int,
    val branchScores: Map<String, Double> // cabangId to finalScore
)
