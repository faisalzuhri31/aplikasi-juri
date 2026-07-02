package com.sarah.features.judge.participantselection

sealed class ParticipantSelectionEffect {
    data class NavigateToScoring(val participantId: String) : ParticipantSelectionEffect()
}