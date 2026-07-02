package com.sarah.features.judge.groupselection

import com.sarah.domain.model.Session
import com.sarah.uikit.ui.component.SnackbarData

data class GroupSelectionUiState(
    val groups: List<String> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val loadingGroup: String? = null,
    val snackbar: SnackbarData? = null,
) {

    fun isReady(group: String): Boolean {
        return session?.activeGroup == group && session.readyJudges.contains(currentUserUid)
    }

    val readyCount: Int
        get() = session?.readyJudges?.size ?: 0
}