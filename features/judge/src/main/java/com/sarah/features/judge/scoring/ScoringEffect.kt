package com.sarah.features.judge.scoring

import com.sarah.uikit.ui.component.SnackbarData

sealed class ScoringEffect {
    object NavigateBackToGroupSelection : ScoringEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : ScoringEffect()
}