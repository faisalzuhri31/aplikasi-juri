package com.sarah.domain.usecase

import com.sarah.domain.model.*
import javax.inject.Inject

class CalculateStatisticsUseCase @Inject constructor() {

    operator fun invoke(
        participants: List<Participant>,
        cabangList: List<Cabang>,
        roundsByCabang: Map<String, List<Round>>,
        allScores: List<Score>
    ): CompetitionStatistics {
        
        // 1. Calculate Branch Statistics
        val branchStats = cabangList.map { cabang ->
            val rounds = roundsByCabang[cabang.id] ?: emptyList()
            
            val participantResults = participants.map { participant ->
                println("STATS_CALC: Calculating for ${participant.name} in Branch ${cabang.name}...")
                
                val roundResults = rounds.map { round ->
                    val judgeScores = allScores.filter { 
                        it.participantId.trim() == participant.id.trim() && 
                        it.sessionId.trim() == round.id.trim()
                    }
                    
                    val errors = judgeScores.map { it.totalError }
                    println("STATS_CALC:   Round=${round.name}, found ${judgeScores.size} scores: $errors")
                    
                    val avgError = calculateAverageError(errors)
                    val score = if (errors.isEmpty()) 0.0 else (16.0 - avgError).coerceAtLeast(0.0)
                    
                    println("STATS_CALC:   Formula: 16 - $avgError = $score")
                    
                    RoundResult(
                        roundId = round.id,
                        roundName = round.name,
                        score = score,
                        judgeErrors = errors
                    )
                }
                
                val totalAvgError = roundResults.sumOf { if (it.judgeErrors.isEmpty()) 0.0 else calculateAverageError(it.judgeErrors) }
                val hasAnyScores = roundResults.any { it.judgeErrors.isNotEmpty() }
                val branchTotalScore = if (hasAnyScores) (16.0 - totalAvgError).coerceAtLeast(0.0) else 0.0
                
                println("STATS_CALC:   Final Branch Score for ${participant.name}: $branchTotalScore")
                
                participant to (branchTotalScore to roundResults)
            }
            
            // Assign ranks for this branch
            val rankedParticipants = assignRanks(participantResults.map { it.first to it.second.first })
            
            val results = rankedParticipants.map { (participant, score, rank) ->
                ParticipantBranchResult(
                    participant = participant,
                    finalScore = score,
                    rank = rank,
                    roundResults = participantResults.find { it.first.id == participant.id }?.second?.second ?: emptyList()
                )
            }
            
            BranchStatistics(
                cabangId = cabang.id,
                cabangName = cabang.name,
                results = results
            )
        }
        
        // 2. Calculate All-Around Statistics
        val allAroundResults = participants.map { participant ->
            val branchScores = branchStats.associate { bStats ->
                val pResult = bStats.results.find { it.participant.id == participant.id }
                bStats.cabangId to (pResult?.finalScore ?: 0.0)
            }
            val totalScore = branchScores.values.sum()
            participant to (totalScore to branchScores)
        }
        
        val rankedAllAround = assignRanks(allAroundResults.map { it.first to it.second.first })
        
        val allAroundStats = AllAroundStatistics(
            results = rankedAllAround.map { (participant, score, rank) ->
                ParticipantAllAroundResult(
                    participant = participant,
                    totalScore = score,
                    rank = rank,
                    branchScores = allAroundResults.find { it.first.id == participant.id }?.second?.second ?: emptyMap()
                )
            }
        )
        
        println("STATS_CALC: Final UI scores (All-Around):")
        allAroundStats.results.forEach { item ->
            println("STATS_CALC:   ${item.participant.name}: ${item.totalScore}")
        }
        
        return CompetitionStatistics(branchStats, allAroundStats)
    }

    private fun calculateAverageError(errors: List<Int>): Double {
        if (errors.isEmpty()) return 0.0
        
        val sorted = errors.sorted()
        val trimmed = if (sorted.size >= 3) {
            sorted.subList(1, sorted.size - 1)
        } else {
            sorted
        }
        
        return trimmed.average()
    }

    private fun assignRanks(results: List<Pair<Participant, Double>>): List<Triple<Participant, Double, Int>> {
        val sortedResults = results.sortedByDescending { it.second }
        val ranked = mutableListOf<Triple<Participant, Double, Int>>()
        
        for (i in sortedResults.indices) {
            if (i > 0 && sortedResults[i].second == sortedResults[i - 1].second) {
                ranked.add(Triple(sortedResults[i].first, sortedResults[i].second, ranked[i - 1].third))
            } else {
                ranked.add(Triple(sortedResults[i].first, sortedResults[i].second, i + 1))
            }
        }
        return ranked
    }
}
