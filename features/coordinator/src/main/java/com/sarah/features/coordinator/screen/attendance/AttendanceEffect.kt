package com.sarah.features.coordinator.screen.attendance

import com.sarah.uikit.ui.component.SnackbarData

sealed class AttendanceEffect {
    data class ShowSnackbar(val snackbar: SnackbarData) : AttendanceEffect()
}