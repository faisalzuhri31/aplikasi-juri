package com.sarah.features.login

import com.sarah.domain.model.User

sealed class LoginEffect {
    data object NavigateToDashboardAdmin : LoginEffect()
    data object NavigateToDashboardJudge : LoginEffect()
    data object NavigateToDashboardCoordinator : LoginEffect()
}
