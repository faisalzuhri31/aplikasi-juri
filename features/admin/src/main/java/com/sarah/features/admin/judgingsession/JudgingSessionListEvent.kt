package com.sarah.features.admin.judgingsession

import com.sarah.uikit.ui.component.SnackbarData

sealed class JudgingSessionListEvent {
    data object OnAddClick : JudgingSessionListEvent()
    data class OnDeleteClick(val sessionId: String) : JudgingSessionListEvent()
    data class OnSessionClick(val sessionId: String) : JudgingSessionListEvent()
    data class OnNameChange(val name: String) : JudgingSessionListEvent()
    data object OnBackClick : JudgingSessionListEvent()
}

sealed class JudgingSessionListEffect {
    data class ShowSnackbar(val snackbar: SnackbarData) : JudgingSessionListEffect()
    data class NavigateToMovementList(val sessionId: String) : JudgingSessionListEffect()
    data object NavigateBack : JudgingSessionListEffect()
}
