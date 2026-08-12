package com.sarah.features.judge.sessionselection

import com.sarah.domain.model.Round
import com.sarah.domain.model.Session

data class SessionSelectionUiState(
    val sessions: List<Round> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val mySubmittedSessions: List<String> = emptyList(),
    val isBrowsing: Boolean = false,
    val currentGroupName: String = "",
    val currentCabangId: String = "",
) {
    fun isSubmitted(sessionId: String): Boolean {
        return mySubmittedSessions.contains(sessionId)
    }

    fun isSessionCompleted(roundId: String): Boolean {
        val groupName = session?.activeGroup ?: currentGroupName
        val cabangId = session?.activeCabangId ?: currentCabangId
        
        if (groupName.isBlank() || cabangId.isBlank()) return false
        
        return session?.completedRoundsByCabangGroup
            ?.get(groupName)
            ?.get(cabangId)
            ?.contains(roundId) == true
    }
}
