package com.sarah.features.judge.groupselection

import com.sarah.domain.model.Session
import com.sarah.uikit.ui.component.SnackbarData

data class GroupSelectionUiState(
    val groups: List<String> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val loadingGroup: String? = null,
    val mySubmittedRoundsByGroup: Map<String, List<String>> = emptyMap(),
    val allRoundIds: List<String> = emptyList(),
    val isBrowsing: Boolean = false,
) {

    fun isReady(group: String): Boolean {
        return session?.phaseSelections?.get(currentUserUid) == group
    }

    fun isSubmitted(group: String): Boolean {
        val submittedRounds = mySubmittedRoundsByGroup[group] ?: return false
        return allRoundIds.isNotEmpty() && allRoundIds.all { submittedRounds.contains(it) }
    }

    fun getReadyCountFor(group: String): Int {
        return session?.phaseSelections?.values?.count { it == group } ?: 0
    }

    fun isGroupCompleted(groupName: String): Boolean {
        return session?.completedGroups?.contains(groupName) ?: false
    }

    val readyCount: Int
        get() = session?.readyJudges?.size ?: 0
}