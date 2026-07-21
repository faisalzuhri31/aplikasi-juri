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
            val allResults = stats?.allAroundStats?.results ?: return emptyMap()
            return allResults
                .groupBy { it.participant.group }
                .mapValues { (_, results) ->
                    if (results.isEmpty()) 0.0
                    else results
                        .map { it.totalScore }
                        .average()
                }
        }

    val topScorer: ParticipantResult? = null // Legacy, maybe remove later
}
