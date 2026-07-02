package com.sarah.features.admin.dashboard

sealed class AdminDashboardEvent {
    object OnJudgeListClick : AdminDashboardEvent()
    object OnParticipantListClick : AdminDashboardEvent()
    object OnMovementListClick : AdminDashboardEvent()
    object OnStatisticsClick : AdminDashboardEvent()
}