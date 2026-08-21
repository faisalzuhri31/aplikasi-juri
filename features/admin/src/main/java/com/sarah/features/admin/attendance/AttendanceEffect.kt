package com.sarah.features.admin.attendance

import com.sarah.uikit.ui.component.SnackbarData

sealed class AttendanceEffect {
    data class ShowSnackbar(val snackbar: SnackbarData) : AttendanceEffect()
}