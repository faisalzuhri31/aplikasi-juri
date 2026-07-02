package com.sarah.features.admin.dashboard

import com.sarah.domain.model.Competition

data class AdminDashboardUiState(
    val competition: Competition? = null,
    val participantCount: Int = 0,
    val judgeCount: Int = 0,
    val presentCount: Int = 0,
    val scoredCount: Int = 0,
    val isLoading: Boolean = false,
)