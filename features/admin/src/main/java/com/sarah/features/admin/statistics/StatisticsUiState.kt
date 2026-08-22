package com.sarah.features.admin.statistics

import com.sarah.domain.model.CompetitionStatistics

data class StatisticsUiState(
    val stats: CompetitionStatistics? = null,
    val selectedGroup: String? = null,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val selectedCabangId: String? = null, // null means All-Around
    val competitionId: String? = null,
) {
    val groups: List<String>
        get() = stats?.allAroundStats?.results
            ?.map { it.groupName }
            ?.distinct()
            ?.sorted()
            ?: emptyList()

    val groupScores: Map<String, Double>
        get() {
            val stats = stats ?: return emptyMap()
            return if (selectedCabangId == null) {
                stats.allAroundStats.results.associate { it.groupName to it.totalScore }
            } else {
                val branch = stats.branchStats.find { it.cabangId == selectedCabangId }
                branch?.results?.associate { it.groupName to it.finalScore } ?: emptyMap()
            }
        }
}
