package com.sarah.domain.usecase

import com.sarah.domain.model.*
import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.repository.ParticipantRepository
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetDetailPenilaianKelompokUseCase @Inject constructor(
    private val participantRepository: ParticipantRepository,
    private val competitionRepository: CompetitionRepository
) {
    suspend operator fun invoke(
        competitionId: String,
        groupId: String,
        sessionFilter: SessionFilter = SessionFilter.SEMUA
    ): AppResult<DetailPenilaianData> {
        return try {
            val participants = participantRepository.observeParticipantsByGroup(competitionId, groupId).first()
            val allScores = participantRepository.observeAllScoresForCompetition(competitionId).first()
            val cabangList = competitionRepository.observeCabang(competitionId).first()
            
            val rounds = mutableListOf<Round>()
            val movementsByRound = mutableMapOf<String, List<Movement>>()
            
            for (cabang in cabangList) {
                val cabangRounds = competitionRepository.observeRounds(competitionId, cabang.id).first()
                rounds.addAll(cabangRounds)
                for (round in cabangRounds) {
                    val movements = competitionRepository.observeMovements(competitionId, cabang.id, round.id).first()
                    movementsByRound[round.id] = movements
                }
            }

            val filteredRounds = when (sessionFilter) {
                SessionFilter.SEMUA -> rounds
                SessionFilter.SESI_1 -> rounds.filter { it.order == 1 }
                SessionFilter.SESI_2 -> rounds.filter { it.order == 2 }
            }

            val pesertaSummaries = participants.map { participant ->
                val participantScores = allScores.filter { it.participantId == participant.id }
                val judgeIds = participantScores.map { it.judgeId }.distinct()
                
                val judgeFinalScores = judgeIds.map { judgeId ->
                    val judgeScoresForParticipant = participantScores.filter { it.judgeId == judgeId }
                    val relevantScores = judgeScoresForParticipant.filter { score ->
                        filteredRounds.any { it.id == score.sessionId }
                    }
                    
                    // Calculation: base 16 - total error in filtered sessions
                    // Wait, if All-Around, it's (16 * num sessions) - total error? 
                    // No, the prompt says "Final Score: 16 - 17 = -1" and "Total Gerakan: 4 (Sesi 1: 3 + Sesi 2: 1)"
                    // This implies the starting score is 16 for the whole set of movements being looked at.
                    val totalError = relevantScores.sumOf { it.totalError }
                    16.0 - totalError
                }

                val trimmedScore = calculateTrimmedScore(judgeFinalScores)
                
                // For summary list, we might want the All-Around score even if filtered? 
                // But the UI shows "15.00" in the list.
                // Let's assume the list reflects the filter.
                
                PesertaSummaryModel(
                    participantId = participant.id,
                    participantName = participant.name,
                    rankingPosition = 0, // Will be set later
                    finalScore = trimmedScore,
                    isComplete = judgeIds.size >= 3,
                    judgeScores = judgeFinalScores,
                    trimmedScore = trimmedScore
                )
            }.sortedByDescending { it.finalScore }

            val rankedSummaries = pesertaSummaries.mapIndexed { index, summary ->
                summary.copy(rankingPosition = index + 1)
            }

            val allMovementsDetail = mutableMapOf<Int, MutableList<GerakanDetailModel>>()
            
            // Only take movements from filtered rounds for the detail view
            for (round in filteredRounds) {
                val movements = movementsByRound[round.id] ?: emptyList()
                val detailList = movements.map { movement ->
                    val judgeScoresDetail = allScores
                        .filter { it.sessionId == round.id }
                        .mapNotNull { score ->
                            val movementScore = score.movements[movement.id]
                            if (movementScore != null) {
                                JudgeScoreDetail(
                                    judgeId = score.judgeId,
                                    judgeNumber = score.judgeNumber,
                                    score = movementScore.score,
                                    note = movementScore.note
                                )
                            } else null
                        }
                    
                    GerakanDetailModel(
                        movementId = movement.id,
                        movementName = movement.name,
                        imageBase64 = movement.imageBase64,
                        sessionNumber = round.order,
                        judgeScoresDetail = judgeScoresDetail
                    )
                }
                allMovementsDetail.getOrPut(round.order) { mutableListOf() }.addAll(detailList)
            }

            AppResult.Success(
                DetailPenilaianData(
                    pesertaSummaries = rankedSummaries,
                    allMovements = allMovementsDetail.mapValues { it.value.toList() },
                    competitionName = "Kompetisi", // Could fetch actual name if needed
                    cabangName = cabangList.joinToString(", ") { it.name },
                    totalPeserta = participants.size,
                    totalSessions = rounds.map { it.order }.distinct().size
                )
            )
        } catch (e: Exception) {
            AppResult.Error.Remote(e.message ?: "Unknown error")
        }
    }

    private fun calculateTrimmedScore(scores: List<Double>): Double {
        if (scores.isEmpty()) return 0.0
        if (scores.size < 3) return scores.average()
        
        val sorted = scores.sorted()
        val trimmed = sorted.subList(1, sorted.size - 1)
        return trimmed.average()
    }
}
