package com.sarah.features.judge.cabang

import com.sarah.uikit.ui.component.SnackbarData

sealed interface CabangSelectionEffect {
    data class NavigateToSessionSelection(
        val isBrowsing: Boolean = false,
        val groupId: String? = null,
        val cabangId: String? = null
    ) : CabangSelectionEffect
    data class ShowSnackbar(val data: SnackbarData) : CabangSelectionEffect
}