package com.sarah.features.admin.judgingsession

import com.sarah.domain.model.JudgingSession

data class JudgingSessionListUiState(
    val sessions: List<JudgingSession> = emptyList(),
    val competitionId: String? = null,
    val isLoading: Boolean = true,
    val isAdding: Boolean = false,
    val newName: String = "",
)
