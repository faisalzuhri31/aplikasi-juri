package com.sarah.domain.model

const val MAX_SCORE_PER_ROUND = 320.0

data class CompetitionStatistics(
    val branchStats: List<BranchStatistics>,
    val allAroundStats: AllAroundStatistics
)

data class BranchStatistics(
    val cabangId: String,
    val cabangName: String,
    val results: List<GroupBranchResult>
)

data class GroupBranchResult(
    val groupName: String,
    val finalScore: Double,
    val rank: Int,
    val roundResults: List<GroupRoundResult>
)

data class GroupRoundResult(
    val roundId: String,
    val roundName: String,
    val score: Double,
    val totalError: Int
)

data class AllAroundStatistics(
    val results: List<GroupAllAroundResult>
)

data class GroupAllAroundResult(
    val groupName: String,
    val totalScore: Double,
    val rank: Int,
    val branchScores: Map<String, Double> // cabangId to finalScore
)
