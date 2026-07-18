package com.sarah.features.judge.groupselection

import com.sarah.domain.model.Session
import com.sarah.uikit.ui.component.SnackbarData

data class GroupSelectionUiState(
    val groups: List<String> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val loadingGroup: String? = null,
) {

    fun isReady(group: String): Boolean {
        return session?.phaseSelections?.get(currentUserUid) == group
    }

    fun getReadyCountFor(group: String): Int {
        return session?.phaseSelections?.values?.count { it == group } ?: 0
    }

    val readyCount: Int
        get() = session?.phaseSelections?.size ?: 0
}