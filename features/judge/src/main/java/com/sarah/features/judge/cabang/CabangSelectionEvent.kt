package com.sarah.features.judge.cabang

sealed interface CabangSelectionEvent {
    data class OnReadyClick(val cabangId: String) : CabangSelectionEvent
    data class OnCabangClick(val cabangId: String) : CabangSelectionEvent
    data class ShowError(val message: String) : CabangSelectionEvent
}
