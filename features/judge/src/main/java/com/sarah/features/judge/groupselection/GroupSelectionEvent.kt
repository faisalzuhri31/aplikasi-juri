package com.sarah.features.judge.groupselection

sealed class GroupSelectionEvent {
    data class OnReadyClick(val group: String) : GroupSelectionEvent()
}