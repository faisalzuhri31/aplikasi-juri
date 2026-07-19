package com.sarah.features.judge.scoring

sealed class ScoringEvent {
    data class OnScoreSelect(val movementId: String, val value: Int?) : ScoringEvent()
    data class OnInputScore(val movementId: String, val value: Int) : ScoringEvent()
    data object OnReadyToNextClick : ScoringEvent()
    data object OnNextStepClick : ScoringEvent()
    data object OnNavigateBackToGroupSelection : ScoringEvent()
}
