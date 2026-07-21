package com.sarah.features.judge.scoring

import com.sarah.uikit.ui.component.SnackbarData

sealed class ScoringEffect {
    data object NavigateToGroupSelection : ScoringEffect()
    data class NavigateToSessionSelection(val groupId: String, val cabangId: String) : ScoringEffect()
    data class NavigateToCabangSelection(val groupId: String) : ScoringEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : ScoringEffect()
}
