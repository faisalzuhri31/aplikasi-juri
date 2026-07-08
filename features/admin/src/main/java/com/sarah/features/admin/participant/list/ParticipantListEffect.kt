package com.sarah.features.admin.participant.list

import com.sarah.uikit.ui.component.SnackbarData

sealed class ParticipantListEffect {
    object NavigateToCreate : ParticipantListEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : ParticipantListEffect()
}