package com.sarah.features.admin.movement

sealed class MovementListEffect {
    data object NavigateBack : MovementListEffect()
}