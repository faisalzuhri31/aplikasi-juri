package com.sarah.features.judge.participantselection

import com.sarah.uikit.ui.component.SnackbarData

sealed class ParticipantSelectionEffect {
    data class NavigateToScoring(val participantId: String) : ParticipantSelectionEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : ParticipantSelectionEffect()
}