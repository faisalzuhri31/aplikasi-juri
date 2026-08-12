package com.sarah.features.judge.cabang

import com.sarah.domain.model.Cabang
import com.sarah.domain.model.Session

data class CabangSelectionUiState(
    val cabangList: List<Cabang> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val mySubmittedSessions: List<String> = emptyList(),
    val cabangToRounds: Map<String, List<String>> = emptyMap(),
    val currentGroupName: String = "",
    val isBrowsing: Boolean = false,
) {
    fun isSubmitted(cabangId: String): Boolean {
        val roundIds = cabangToRounds[cabangId] ?: return false
        return roundIds.isNotEmpty() && roundIds.all { mySubmittedSessions.contains(it) }
    }

    fun isCabangCompleted(cabangId: String): Boolean {
        val groupName = session?.activeGroup ?: currentGroupName
        if (groupName.isBlank()) return false
        return session?.completedCabangByGroup?.get(groupName)?.contains(cabangId) == true
    }
}
