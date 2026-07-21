package com.sarah.features.judge.groupselection

sealed class GroupSelectionEvent {
    data class OnReadyClick(val group: String) : GroupSelectionEvent()
//    data class OnGroupClick(val group: String) : GroupSelectionEvent()
    data class ShowError(val message: String) : GroupSelectionEvent()
}
