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
        val groups = participants.map { it.group.trim() }.distinct().filter { it.isNotBlank() }
        val participantsByGroup = participants.groupBy { it.group.trim() }
        
        val branchStats = cabangList.map { cabang ->
            val rounds = roundsByCabang[cabang.id] ?: emptyList()
            
            val groupResults = groups.map { groupName ->
                val groupParticipants = participantsByGroup[groupName] ?: emptyList()
                
                val roundResults = rounds.map { round ->
                    val groupScores = groupParticipants.map { participant ->
                        allScores.find {
                            it.participantId.trim() == participant.id.trim() && 
                            it.sessionId.trim() == round.id.trim()
                        }
                    }

                    val isComplete = groupScores.all { it != null }

                    val totalError = groupScores.sumOf { it?.totalError ?: 0 }
                    val score = if (isComplete && groupParticipants.isNotEmpty()) {
                        (MAX_SCORE_PER_ROUND - totalError).coerceAtLeast(0.0)
                    } else {
                        0.0
                    }

                    GroupRoundResult(
                        roundId = round.id,
                        roundName = round.name,
                        score = score,
                        totalError = totalError
                    )
                }
                
                val branchTotalScore = roundResults.sumOf { it.score }
                groupName to (branchTotalScore to roundResults)
            }
            
            val rankedGroups = assignRanks(groupResults.map { it.first to it.second.first })
            
            val results = rankedGroups.map { (groupName, score, rank) ->
                GroupBranchResult(
                    groupName = groupName,
                    finalScore = score,
                    rank = rank,
                    roundResults = groupResults.find { it.first == groupName }?.second?.second ?: emptyList()
                )
            }
            
            BranchStatistics(
                cabangId = cabang.id,
                cabangName = cabang.name,
                results = results
            )
        }
        
        val allAroundResults = groups.map { groupName ->
            val branchScores = branchStats.associate { bStats ->
                val gResult = bStats.results.find { it.groupName == groupName }
                bStats.cabangId to (gResult?.finalScore ?: 0.0)
            }
            val totalScore = branchScores.values.sum()
            groupName to (totalScore to branchScores)
        }
        
        val rankedAllAround = assignRanks(allAroundResults.map { it.first to it.second.first })
        
        val allAroundStats = AllAroundStatistics(
            results = rankedAllAround.map { (groupName, score, rank) ->
                GroupAllAroundResult(
                    groupName = groupName,
                    totalScore = score,
                    rank = rank,
                    branchScores = allAroundResults.find { it.first == groupName }?.second?.second ?: emptyMap()
                )
            }
        )
        
        return CompetitionStatistics(branchStats, allAroundStats)
    }

    private fun assignRanks(results: List<Pair<String, Double>>): List<Triple<String, Double, Int>> {
        val sortedResults = results.sortedByDescending { it.second }
        val ranked = mutableListOf<Triple<String, Double, Int>>()
        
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
