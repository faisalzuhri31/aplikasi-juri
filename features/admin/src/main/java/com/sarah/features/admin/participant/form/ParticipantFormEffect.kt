package com.sarah.features.admin.participant.form

import com.sarah.uikit.ui.component.SnackbarData

sealed class ParticipantFormEffect {
    object NavigateBack : ParticipantFormEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : ParticipantFormEffect()
}