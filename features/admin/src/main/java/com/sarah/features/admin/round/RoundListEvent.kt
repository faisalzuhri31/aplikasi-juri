package com.sarah.features.admin.round

sealed class RoundListEvent {
    data object OnAddClick : RoundListEvent()
    data class OnDeleteClick(val roundId: String) : RoundListEvent()
    data class OnRoundClick(val roundId: String) : RoundListEvent()
    data class OnNameChange(val name: String) : RoundListEvent()
    data object OnBackClick : RoundListEvent()
}
