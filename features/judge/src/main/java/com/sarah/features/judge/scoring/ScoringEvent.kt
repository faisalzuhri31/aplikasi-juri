package com.sarah.features.judge.scoring

sealed class ScoringEvent {
    data class OnScoreSelect(val movementId: String, val value: Int?) : ScoringEvent()
    data object OnReadyToNextClick : ScoringEvent()
    data object OnSubmitClick : ScoringEvent()
    data object OnNavigateBackToGroupSelection : ScoringEvent()
}