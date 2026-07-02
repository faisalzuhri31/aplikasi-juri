package com.sarah.features.judge.participantselection

import com.sarah.domain.model.Participant
import com.sarah.domain.model.Session
import com.sarah.uikit.ui.component.SnackbarData

data class ParticipantSelectionUiState(
    val participants: List<Participant> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val isLoading: Boolean = false,
    val snackbar: SnackbarData? = null,
) {
    val claimedParticipantIds: Set<String>
        get() = session?.assignedJudges
            ?.filter { it.key != currentUserUid }
            ?.values
            ?.toSet()
            ?: emptySet()

    val myParticipantId: String?
        get() = session?.assignedJudges?.get(currentUserUid)

    val assignedCount: Int
        get() = session?.assignedJudges?.size ?: 0
}