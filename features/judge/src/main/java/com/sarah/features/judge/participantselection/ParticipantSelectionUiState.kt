package com.sarah.features.judge.participantselection

import com.sarah.domain.model.Participant
import com.sarah.domain.model.Session

data class ParticipantSelectionUiState(
    val participants: List<Participant> = emptyList(),
    val session: Session? = null,
    val isLoading: Boolean = false,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val loadingParticipantId: String? = null,
    val mySubmittedParticipantIds: Set<String> = emptySet(),
    val judgeNameMapping: Map<String, String> = emptyMap(),
    val isBrowsing: Boolean = false,
) {
    val assignedCount: Int
        get() = session?.assignedJudges?.size ?: 0

    val statusMessage: String
        get() = "$assignedCount juri sudah memilih peserta"

    fun getJudgeName(judgeUid: String): String? = judgeNameMapping[judgeUid]

    fun getJuriNamesForParticipant(participantId: String): Set<String> {
        val assigned = session?.assignedJudges ?: return emptySet()
        return assigned.filter { it.value == participantId }
            .map { getJudgeName(it.key) ?: "Juri" }
            .toSet()
    }

    fun isParticipantTakenByOther(participantId: String, currentUserUid: String): Boolean {
        val assigned = session?.assignedJudges ?: return false
        return assigned.values.contains(participantId) && assigned[currentUserUid] != participantId
    }

    fun getCurrentUserSelectedParticipant(currentUserUid: String): String? {
        return session?.assignedJudges?.get(currentUserUid)
    }

    fun isParticipantSubmitted(participantId: String): Boolean {
        return mySubmittedParticipantIds.contains(participantId)
    }
}
