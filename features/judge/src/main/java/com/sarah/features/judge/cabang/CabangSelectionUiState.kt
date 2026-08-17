package com.sarah.features.judge.cabang

import com.sarah.domain.model.Cabang
import com.sarah.domain.model.Participant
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
    fun isCompleted(cabangId: String): Boolean {
        val roundIds = cabangToRounds[cabangId] ?: return false

        return roundIds.all { roundId ->
            mySubmittedSessions.contains(roundId)
        }
    }
}
