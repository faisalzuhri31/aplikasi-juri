package com.sarah.features.admin.cabang

import com.sarah.uikit.ui.component.SnackbarData

sealed class CabangListEffect {
    data class ShowSnackbar(val data: SnackbarData) : CabangListEffect()
    data object NavigateBack : CabangListEffect()
    data class NavigateToRoundList(val cabangId: String) : CabangListEffect()
}
