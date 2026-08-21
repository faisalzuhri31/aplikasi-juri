package com.sarah.features.admin.dashboard

sealed class AdminDashboardEvent {
    data object OnJudgeListClick : AdminDashboardEvent()
    data object OnParticipantListClick : AdminDashboardEvent()
    data object OnMovementListClick : AdminDashboardEvent()
    data object OnStatisticsClick : AdminDashboardEvent()
    data object OnSessionListClick : AdminDashboardEvent()
    data object OnAttendanceClick : AdminDashboardEvent()
}