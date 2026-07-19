package com.sarah.features.judge.groupselection

import com.sarah.uikit.ui.component.SnackbarData

sealed class GroupSelectionEffect {
    data object NavigateToParticipantSelection : GroupSelectionEffect()
    data class NavigateToSessionSelection(
        val isBrowsing: Boolean = false,
        val groupId: String? = null
    ) : GroupSelectionEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : GroupSelectionEffect()
}