package com.sarah.features.admin.statistics

sealed class StatisticsEffect {
    data object NavigateBack : StatisticsEffect()
}