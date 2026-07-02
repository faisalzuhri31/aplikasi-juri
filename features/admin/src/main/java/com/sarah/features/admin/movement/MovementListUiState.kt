package com.sarah.features.admin.movement

import com.sarah.domain.model.Movement
import com.sarah.uikit.ui.component.SnackbarData

data class MovementListUiState(
    val movements: List<Movement> = emptyList(),
    val newMovementName: String = "",
    val competitionId: String? = null,
    val isLoading: Boolean = false,
    val isAdding: Boolean = false,
    val snackbar: SnackbarData? = null,
)