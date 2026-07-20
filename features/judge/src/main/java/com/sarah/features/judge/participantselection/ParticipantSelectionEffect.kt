package com.sarah.features.judge.participantselection

import com.sarah.uikit.ui.component.SnackbarData

sealed class ParticipantSelectionEffect {
    data class NavigateToScoring(
        val participantId: String,
        val roundId: String,
        val cabangId: String,
        val groupId: String
    ) : ParticipantSelectionEffect()
    data object NavigateBack : ParticipantSelectionEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : ParticipantSelectionEffect()
}
