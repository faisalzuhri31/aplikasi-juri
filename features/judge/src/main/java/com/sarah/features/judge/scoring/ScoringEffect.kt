package com.sarah.features.judge.scoring

import com.sarah.uikit.ui.component.SnackbarData

sealed class ScoringEffect {
    data class ShowSnackbar(val snackbar: SnackbarData) : ScoringEffect()
    data object NavigateToGroupSelection : ScoringEffect()
}
