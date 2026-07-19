package com.sarah.features.judge.participantselection

import com.sarah.domain.constant.REQUIRED_JUDGE_COUNT
import com.sarah.domain.model.Participant
import com.sarah.domain.model.Session

data class ParticipantSelectionUiState(
    val participants: List<Participant> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val isLoading: Boolean = false,
    val isBrowsing: Boolean = false,
    val mySubmittedParticipantIds: Set<String> = emptySet(),
    val judgeNameMapping: Map<String, String> = emptyMap(),
    val loadingParticipantId: String? = null,
) {
    val assignedCount: Int
        get() = session?.assignedJudges?.size ?: 0

    val allJudgesAssigned: Boolean
        get() = assignedCount >= REQUIRED_JUDGE_COUNT

    val participantsWithJudge: Map<String, String>
        get() {
            val result = mutableMapOf<String, String>()
            session?.assignedJudges?.forEach { (judgeUid, participantId) ->
                val judgeName = judgeNameMapping[judgeUid] ?: "Juri $judgeUid"
                result[participantId] = judgeName
            }
            return result
        }

    fun getJudgeForParticipant(participantId: String): String? {
        return participantsWithJudge[participantId]
    }

    fun canSelectParticipant(participantId: String, currentUserUid: String): Boolean {
        val assigned = session?.assignedJudges ?: return true
        val isAlreadySelected = assigned[currentUserUid] == participantId
        val isTakenByOther = assigned.values.contains(participantId) && assigned[currentUserUid] != participantId
        return isAlreadySelected || !isTakenByOther
    }

    fun isParticipantTakenByOther(participantId: String, currentUserUid: String): Boolean {
        val assigned = session?.assignedJudges ?: return false
        return assigned.any { (judgeUid, pId) ->
            pId == participantId && judgeUid != currentUserUid
        }
    }

    val statusMessage: String
        get() = "$assignedCount / $REQUIRED_JUDGE_COUNT juri sudah memilih peserta"

    val disabledParticipants: Set<String>
        get() {
            val assigned = session?.assignedJudges ?: return emptySet()
            return assigned.values.toSet()
        }

    fun hasCurrentUserAssigned(currentUserUid: String): Boolean {
        return session?.assignedJudges?.containsKey(currentUserUid) ?: false
    }

    fun getCurrentUserSelectedParticipant(currentUserUid: String): String? {
        return session?.assignedJudges?.get(currentUserUid)
    }
}
