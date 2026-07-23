package com.sarah.features.admin.movement

sealed class MovementListEvent {
    data class OnNewMovementNameChange(val value: String) : MovementListEvent()
    object OnAddMovement : MovementListEvent()
    data class OnDeleteMovement(val movementId: String) : MovementListEvent()
    object OnNavigateBack : MovementListEvent()
}
