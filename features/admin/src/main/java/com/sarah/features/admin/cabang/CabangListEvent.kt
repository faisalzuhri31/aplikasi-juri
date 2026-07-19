package com.sarah.features.admin.cabang

sealed class CabangListEvent {
    data object OnAddClick : CabangListEvent()
    data class OnDeleteClick(val cabangId: String) : CabangListEvent()
    data class OnCabangClick(val cabangId: String) : CabangListEvent()
    data class OnNameChange(val name: String) : CabangListEvent()
    data object OnBackClick : CabangListEvent()
}
