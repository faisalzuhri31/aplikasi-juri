package com.sarah.features.judge.groupselection

import com.sarah.uikit.ui.component.SnackbarData

sealed class GroupSelectionEffect {
    data class NavigateToCabangSelection(val groupId: String? = null) : GroupSelectionEffect()
    data class NavigateToSessionSelection(val groupId: String? = null) : GroupSelectionEffect()
    data class NavigateToParticipantSelection(
        val groupId: String? = null,
        val roundId: String? = null,
        val cabangId: String? = null
    ) : GroupSelectionEffect()
    data class NavigateToScoring(
        val participantId: String,
        val roundId: String,
        val cabangId: String,
        val groupId: String? = null
    ) : GroupSelectionEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : GroupSelectionEffect()
}