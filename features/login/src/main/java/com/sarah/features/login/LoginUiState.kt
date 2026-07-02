package com.sarah.features.login

import com.sarah.uikit.ui.component.SnackbarData

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val usernameError: String? = null,
    val passwordError: String? = null,
    val snackbar: SnackbarData? = null,
)