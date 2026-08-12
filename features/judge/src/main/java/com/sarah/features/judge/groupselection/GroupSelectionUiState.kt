package com.sarah.features.judge.groupselection

import com.sarah.domain.model.Session

data class GroupSelectionUiState(
    val groups: List<String> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val mySubmittedRoundsByGroup: Map<String, List<String>> = emptyMap(),
    val allRoundIds: List<String> = emptyList(),
    val isBrowsing: Boolean = false,
) {
    fun isSubmitted(group: String): Boolean {
        val submittedRounds = mySubmittedRoundsByGroup[group] ?: return false
        return allRoundIds.isNotEmpty() && allRoundIds.all { submittedRounds.contains(it) }
    }

    fun isGroupCompleted(groupName: String): Boolean {
        return session?.completedGroups?.contains(groupName) ?: false
    }
}
