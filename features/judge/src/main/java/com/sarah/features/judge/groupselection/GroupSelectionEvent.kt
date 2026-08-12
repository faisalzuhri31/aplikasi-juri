package com.sarah.features.judge.groupselection

sealed class GroupSelectionEvent {
    data class OnGroupClick(val groupId: String) : GroupSelectionEvent()
    data class ShowError(val message: String) : GroupSelectionEvent()
}
