package com.sarah.features.admin.movement

sealed class MovementListEvent {
    data object OnAddClick : MovementListEvent()
    data class OnDeleteClick(val movementId: String) : MovementListEvent()
    data class OnMovementClick(val movementId: String) : MovementListEvent()
    data class OnNameChange(val name: String) : MovementListEvent()
    data object OnBackClick : MovementListEvent()
    data object OnFabClick : MovementListEvent()
}