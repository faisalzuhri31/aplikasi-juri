package com.sarah.features.admin.movement

import com.sarah.uikit.ui.component.SnackbarData

sealed class MovementEditEffect {
    data object NavigateBack : MovementEditEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : MovementEditEffect()
}
