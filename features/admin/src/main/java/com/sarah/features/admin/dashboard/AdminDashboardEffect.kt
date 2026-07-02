package com.sarah.features.admin.dashboard

sealed class AdminDashboardEffect {
    object NavigateToJudgeList : AdminDashboardEffect()
    object NavigateToParticipantList : AdminDashboardEffect()
    object NavigateToMovementList : AdminDashboardEffect()
    object NavigateToStatistics : AdminDashboardEffect()
}