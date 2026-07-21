package com.sarah.domain.usecase

import com.sarah.domain.model.*
import com.sarah.domain.repository.CompetitionRepository
import com.sarah.domain.repository.ParticipantRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveCompetitionStatisticsUseCase @Inject constructor(
    private val participantRepository: ParticipantRepository,
    private val competitionRepository: CompetitionRepository,
    private val calculateStatistics: CalculateStatisticsUseCase
) {
    operator fun invoke(competitionId: String): Flow<CompetitionStatistics> {
        val participantsFlow = participantRepository.observeParticipants(competitionId)
        val cabangListFlow = competitionRepository.observeCabang(competitionId)
        val allScoresFlow = participantRepository.observeAllScoresForCompetition(competitionId)

        return combine(participantsFlow, cabangListFlow, allScoresFlow) { participants, cabangList, allScores ->
            println("STATS_CALC: Participants loaded: ${participants.size}")
            participants.forEach { p ->
                println("STATS_CALC:   - ${p.name} (${p.group}), order: ${p.order}")
            }
            println("STATS_CALC: Cabang loaded: ${cabangList.size}")
            println("STATS_CALC: All scores loaded: ${allScores.size}")

            Triple(participants, cabangList, allScores)
        }.flatMapLatest { (participants, cabangList, allScores) ->
            if (cabangList.isEmpty()) {
                return@flatMapLatest flowOf(CompetitionStatistics(emptyList(), AllAroundStatistics(emptyList())))
            }
            
            val roundsFlows = cabangList.map { cabang ->
                competitionRepository.observeRounds(competitionId, cabang.id)
                    .map { rounds -> cabang.id to rounds }
            }
            
            combine(roundsFlows) { pairs ->
                val roundsByCabang = pairs.associate { it as Pair<String, List<Round>> }
                calculateStatistics(participants, cabangList, roundsByCabang, allScores)
            }
        }
    }
}
