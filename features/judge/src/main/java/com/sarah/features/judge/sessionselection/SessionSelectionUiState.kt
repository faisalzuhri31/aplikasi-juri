package com.sarah.features.judge.sessionselection

import com.sarah.domain.model.JudgingSession
import com.sarah.domain.model.Session

data class SessionSelectionUiState(
    val sessions: List<JudgingSession> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val loadingSessionId: String? = null,
) {
    fun isReady(sessionId: String): Boolean {
        return session?.phaseSelections?.get(currentUserUid) == sessionId
    }

    fun getReadyCountFor(sessionId: String): Int {
        return session?.phaseSelections?.values?.count { it == sessionId } ?: 0
    }

    val readyCount: Int
        get() = session?.phaseSelections?.size ?: 0
}
