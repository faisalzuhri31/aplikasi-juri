package com.sarah.features.judge.scoring

sealed class ScoringEvent {
    data class OnScoreSelect(val movementId: String, val value: Int?) : ScoringEvent()
    data class OnInputScore(val movementId: String, val value: Int) : ScoringEvent()
    data object OnNextStepClick : ScoringEvent()
    data object OnNextUnscored : ScoringEvent()
    data object OnPreviousUnscored : ScoringEvent()
    data object OnBackPressed : ScoringEvent()
    data object OnConfirmContinue : ScoringEvent()
    data class OnNoteChange(val movementId: String, val note: String) : ScoringEvent()
}
