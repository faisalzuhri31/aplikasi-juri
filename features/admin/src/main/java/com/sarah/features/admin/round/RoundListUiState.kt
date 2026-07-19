package com.sarah.features.admin.round

import com.sarah.domain.model.Round

data class RoundListUiState(
    val competitionId: String? = null,
    val cabangId: String = "",
    val rounds: List<Round> = emptyList(),
    val newName: String = "",
    val isAdding: Boolean = false,
    val isLoading: Boolean = true
)
