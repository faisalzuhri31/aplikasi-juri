package com.sarah.features.admin.participant.form

import com.sarah.uikit.ui.component.SnackbarData

data class ParticipantFormUiState(
    val name: String = "",
    val group: String = "",
    val order: String = "",
    val isLoading: Boolean = false,
    val nameError: String? = null,
    val groupError: String? = null,
    val snackbar: SnackbarData? = null,
)