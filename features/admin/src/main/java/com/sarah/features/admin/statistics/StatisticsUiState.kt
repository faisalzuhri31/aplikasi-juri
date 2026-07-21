package com.sarah.features.admin.statistics

import com.sarah.domain.model.CompetitionStatistics
import com.sarah.domain.model.ParticipantResult

data class StatisticsUiState(
    val stats: CompetitionStatistics? = null,
    val selectedGroup: String? = null,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val selectedCabangId: String? = null, // null means All-Around
) {
    val results: List<ParticipantResult> = emptyList() // Legacy, maybe remove later

    val groups: List<String>
        get() = stats?.allAroundStats?.results
            ?.map { it.participant.group }
            ?.distinct()
            ?.sorted()
            ?: emptyList()

    val groupAverages: Map<String, Double>
        get() {
            val stats = stats ?: return emptyMap()
            val results = if (selectedCabangId == null) {
                stats.allAroundStats.results.map { it.participant.group to it.totalScore }
            } else {
                val branch = stats.branchStats.find { it.cabangId == selectedCabangId }
                branch?.results?.map { it.participant.group to it.finalScore } ?: emptyList()
            }

            return results
                .groupBy({ it.first }, { it.second })
                .mapValues { (_, scores) ->
                    if (scores.isEmpty()) 0.0 else scores.average()
                }
        }

    val topScorer: ParticipantResult? = null // Legacy, maybe remove later
}
