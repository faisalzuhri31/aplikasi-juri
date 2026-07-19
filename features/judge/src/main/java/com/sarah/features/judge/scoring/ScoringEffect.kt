package com.sarah.features.judge.scoring

import com.sarah.uikit.ui.component.SnackbarData

sealed class ScoringEffect {
    data object NavigateBackToGroupSelection : ScoringEffect()
    data object NavigateBackToSessionSelection : ScoringEffect()
    data class NavigateToSessionSelection(val isBrowsing: Boolean, val groupId: String? = null) : ScoringEffect()
    data class NavigateToCabangSelection(val isBrowsing: Boolean, val groupId: String? = null) : ScoringEffect()
    data class NavigateToGroupSelection(val isBrowsing: Boolean) : ScoringEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : ScoringEffect()
}
