package com.sarah.features.admin.statistics

sealed class StatisticsEvent {
    data class OnGroupFilterSelect(val group: String?) : StatisticsEvent()
    data class OnCabangFilterSelect(val cabangId: String?) : StatisticsEvent()
    data object OnNavigateBack : StatisticsEvent()
}
