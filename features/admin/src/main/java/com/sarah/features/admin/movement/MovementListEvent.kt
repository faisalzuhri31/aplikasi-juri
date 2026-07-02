package com.sarah.features.admin.movement

sealed class MovementListEvent {
    data class OnNewMovementNameChange(val value: String) : MovementListEvent()
    object OnAddMovement : MovementListEvent()
    object OnNavigateBack : MovementListEvent()
}