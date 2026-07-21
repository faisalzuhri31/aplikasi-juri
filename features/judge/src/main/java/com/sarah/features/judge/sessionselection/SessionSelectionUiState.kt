package com.sarah.features.judge.sessionselection

import com.sarah.domain.model.Round
import com.sarah.domain.model.Session

data class SessionSelectionUiState(
    val sessions: List<Round> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val loadingSessionId: String? = null,
    val mySubmittedSessions: List<String> = emptyList(),
    val isBrowsing: Boolean = false,
    val selectedSessionId: String? = null,
    val currentGroupName: String = "",
    val currentCabangId: String = "",
) {
    fun isReady(sessionId: String): Boolean {
        return session?.phaseSelections?.get(currentUserUid) == sessionId
    }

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

    fun getReadyCountFor(sessionId: String): Int {
        return session?.phaseSelections?.values?.count { it == sessionId } ?: 0
    }

    val readyCount: Int
        get() = session?.readyJudges?.size ?: 0
}
