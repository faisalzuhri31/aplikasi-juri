package com.sarah.features.judge.groupselection

sealed class GroupSelectionEffect {
    data object NavigateToParticipantSelection : GroupSelectionEffect()
}