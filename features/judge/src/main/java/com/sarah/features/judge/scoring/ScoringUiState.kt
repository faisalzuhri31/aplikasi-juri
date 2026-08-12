package com.sarah.features.judge.scoring

import com.sarah.domain.model.Movement
import com.sarah.domain.model.Participant
import com.sarah.domain.model.Session

data class ScoringUiState(
    val participant: Participant? = null,
    val movements: List<Movement> = emptyList(),
    val session: Session? = null,
    val currentUserUid: String = "",
    val scoreInputs: Map<String, Int> = emptyMap(),
    val isLoading: Boolean = false,
    val isInputLoading: Boolean = false,
    val isSubmitted: Boolean = false,
    val isCurrentMovementSaved: Boolean = false,
    val currentRoundId: String = "",
    val showConfirmBackDialog: Boolean = false,
    val scoredMovementIds: Set<String> = emptySet(),
    val remainingMovements: List<Movement> = emptyList(),
    val currentMovementIndex: Int = 0,
) {
    val currentMovement: Movement?
        get() = movements.getOrNull(currentMovementIndex)

    val totalError: Int
        get() = scoreInputs.values.sum()

    val isCurrentMovementScored: Boolean
        get() = currentMovement?.id?.let { scoreInputs.containsKey(it) } == true

    val isLastMovement: Boolean
        get() = movements.isNotEmpty() && currentMovementIndex == movements.size - 1
}
