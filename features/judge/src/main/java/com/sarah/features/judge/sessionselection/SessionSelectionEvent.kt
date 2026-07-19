package com.sarah.features.judge.sessionselection

import com.sarah.uikit.ui.component.SnackbarData

sealed class SessionSelectionEvent {
    data class OnReadyClick(val sessionId: String) : SessionSelectionEvent()
    data class OnSessionClick(val sessionId: String) : SessionSelectionEvent()
    data class ShowError(val message: String) : SessionSelectionEvent()
}


sealed class SessionSelectionEffect {
    data class ShowSnackbar(val snackbar: SnackbarData) : SessionSelectionEffect()
    data class NavigateToParticipantSelection(
        val isBrowsing: Boolean = false,
        val groupId: String? = null,
        val roundId: String? = null
    ) : SessionSelectionEffect()
}
