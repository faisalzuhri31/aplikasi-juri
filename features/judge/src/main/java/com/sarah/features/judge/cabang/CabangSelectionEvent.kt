package com.sarah.features.judge.cabang

sealed interface CabangSelectionEvent {
    data class OnReadyClick(val cabangId: String) : CabangSelectionEvent
}