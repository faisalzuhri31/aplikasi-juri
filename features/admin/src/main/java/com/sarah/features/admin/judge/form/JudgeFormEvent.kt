package com.sarah.features.admin.judge.form

import android.net.Uri

sealed class JudgeFormEvent {
    data class OnExpertiseChange(val expertise: String) : JudgeFormEvent()
    data class OnDisplayNameChange(val displayName: String) : JudgeFormEvent()
    data class OnJudgeNumberChange(val judgeNumber: Int) : JudgeFormEvent()
    data class OnUsernameChange(val username: String) : JudgeFormEvent()
    data class OnPasswordChange(val password: String) : JudgeFormEvent()
    data class OnIsActiveChange(val isActive: Boolean) : JudgeFormEvent()
    data class OnPhotoSelected(val uri: Uri?) : JudgeFormEvent()
    data object OnSaveClick : JudgeFormEvent()
    data object OnNavigateBack : JudgeFormEvent()
    data object OnTogglePasswordVisibility : JudgeFormEvent()
}