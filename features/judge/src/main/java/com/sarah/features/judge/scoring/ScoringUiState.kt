package com.sarah.features.judge.scoring

import com.sarah.domain.model.Movement
import com.sarah.domain.model.Participant
import com.sarah.domain.model.Session
import com.sarah.uikit.ui.component.SnackbarData

data class ScoringUiState(
    val participant: Participant? = null,
    val movements: List<Movement> = emptyList(),
    val session: Session? = null,
    val currentUserUid: String = "",
    val scoreInputs: Map<String, Int> = emptyMap(),
    val isLoading: Boolean = false,
    val isSubmitted: Boolean = false,
    val snackbar: SnackbarData? = null,
    val timerSeconds: Int = 30,
) {
    val currentMovement: Movement?
        get() = movements.getOrNull(session?.currentMovementIndex ?: 0)

    val totalError: Int
        get() = scoreInputs.values.sum()

    val isCurrentUserReady: Boolean
        get() = session?.readyJudges?.contains(currentUserUid) == true

    val readyCount: Int
        get() = session?.readyJudges?.size ?: 0

    val isCurrentMovementScored: Boolean
        get() = currentMovement?.id?.let { scoreInputs.containsKey(it) } == true

    val isAllMovementsScored: Boolean
        get() = movements.isNotEmpty() &&
                movements.all { scoreInputs.containsKey(it.id) }
}