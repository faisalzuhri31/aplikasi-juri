package com.sarah.features.admin.judge.form

import android.net.Uri
import com.sarah.features.admin.judge.enum.JudgeFormMode

data class JudgeFormUiState(
    val mode: JudgeFormMode = JudgeFormMode.CREATE,
    val uid: String = "",
    val displayName: String = "",
    val username: String = "",
    val password: String = "",
    val expertise: String = "",
    val judgeNumber: Int = 0,
    val isActive: Boolean = true,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val loadingMessage: String? = null,
    val selectedPhotoUri: Uri? = null,
    val photoBase64: String? = null,
    val displayNameError: String? = null,
    val usernameError: String? = null,
    val passwordError: String? = null,
)