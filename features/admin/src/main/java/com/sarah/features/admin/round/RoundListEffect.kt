package com.sarah.features.admin.round

import com.sarah.uikit.ui.component.SnackbarData

sealed class RoundListEffect {
    data class ShowSnackbar(val data: SnackbarData) : RoundListEffect()
    data object NavigateBack : RoundListEffect()
    data class NavigateToMovementList(val cabangId: String, val roundId: String) : RoundListEffect()
}
