package com.sarah.features.admin.movement

import com.sarah.domain.model.Movement

data class MovementListUiState(
    val competitionId: String? = null,
    val cabangId: String? = null,
    val roundId: String? = null,
    val movementList: List<Movement> = emptyList(),
    val newName: String = "",
    val isAdding: Boolean = false,
    val isLoading: Boolean = true
)