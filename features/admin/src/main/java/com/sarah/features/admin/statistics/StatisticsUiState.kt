package com.sarah.features.admin.statistics

import com.sarah.domain.model.ParticipantResult

data class StatisticsUiState(
    val results: List<ParticipantResult> = emptyList(),
    val selectedGroup: String? = null,
    val isLoading: Boolean = false,
) {
    val groups: List<String>
        get() = results
            .map { it.participant.group }
            .distinct()
            .sorted()

    val filteredResults: List<ParticipantResult>
        get() = if (selectedGroup == null) results
        else results.filter { it.participant.group == selectedGroup }

    val groupAverages: Map<String, Double>
        get() = results
            .groupBy { it.participant.group }
            .mapValues { (_, results) ->
                if (results.isEmpty()) 0.0
                else results
                    .filter { it.finalScore > 0 }
                    .map { it.finalScore }
                    .average()
                    .let { if (it.isNaN()) 0.0 else it }
            }

    val topScorer: ParticipantResult?
        get() = results
            .filter { it.finalScore > 0 }
            .minByOrNull { it.finalScore }
}