package com.sarah.features.login

import com.sarah.uikit.ui.component.SnackbarData

sealed class LoginEffect {
    data object NavigateToDashboardAdmin : LoginEffect()
    data object NavigateToDashboardJudge : LoginEffect()
    data object NavigateToDashboardCoordinator : LoginEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : LoginEffect()
}
