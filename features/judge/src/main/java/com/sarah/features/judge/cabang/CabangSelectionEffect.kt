package com.sarah.features.judge.cabang

import com.sarah.uikit.ui.component.SnackbarData

sealed interface CabangSelectionEffect {
    data object NavigateToSessionSelection : CabangSelectionEffect
    data class ShowSnackbar(val data: SnackbarData) : CabangSelectionEffect
}