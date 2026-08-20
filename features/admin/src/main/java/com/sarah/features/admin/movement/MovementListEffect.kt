package com.sarah.features.admin.movement

import com.sarah.uikit.ui.component.SnackbarData

sealed class MovementListEffect {
    data object NavigateBack : MovementListEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : MovementListEffect()
    data class NavigateToEdit(val movementId: String) : MovementListEffect()
}