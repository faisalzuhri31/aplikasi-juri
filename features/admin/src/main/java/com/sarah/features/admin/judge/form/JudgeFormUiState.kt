package com.sarah.features.admin.judge.form

import com.sarah.features.admin.judge.enum.JudgeFormMode
import com.sarah.uikit.ui.component.SnackbarData

data class JudgeFormUiState(
    val mode: JudgeFormMode = JudgeFormMode.CREATE,
    val uid: String = "",
    val displayName: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val expertise: String = "",
    val judgeNumber: Int = 0,
    val isActive: Boolean = true,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val displayNameError: String? = null,
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val snackbar: SnackbarData? = null,
)