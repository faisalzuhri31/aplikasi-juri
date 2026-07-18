package com.sarah.features.admin.dashboard

sealed class AdminDashboardEffect {
    data object NavigateToJudgeList : AdminDashboardEffect()
    data object NavigateToParticipantList : AdminDashboardEffect()
    data object NavigateToMovementList : AdminDashboardEffect()
    data object NavigateToStatistics : AdminDashboardEffect()
    data object NavigateToSessionList : AdminDashboardEffect()
}