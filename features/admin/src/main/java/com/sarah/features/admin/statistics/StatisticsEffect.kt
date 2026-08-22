package com.sarah.features.admin.statistics

sealed class StatisticsEffect {
    data object NavigateBack : StatisticsEffect()
    data class NavigateToDetailPenilaian(
        val groupId: String,
        val competitionId: String,
        val cabangId: String? = null
    ) : StatisticsEffect()
}