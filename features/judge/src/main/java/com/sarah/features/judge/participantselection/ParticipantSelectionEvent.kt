package com.sarah.features.judge.participantselection

sealed class ParticipantSelectionEvent {
    data class OnNavigateToScoring(val participantId: String) : ParticipantSelectionEvent()
    data class ShowError(val message: String) : ParticipantSelectionEvent()
}
