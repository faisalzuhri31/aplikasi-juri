package com.sarah.features.judge.sessionselection

import com.sarah.uikit.ui.component.SnackbarData

sealed class SessionSelectionEvent {
    data class OnReadyClick(val sessionId: String) : SessionSelectionEvent()
}

sealed class SessionSelectionEffect {
    data class ShowSnackbar(val snackbar: SnackbarData) : SessionSelectionEffect()
    data object NavigateToGroupSelection : SessionSelectionEffect()
}
