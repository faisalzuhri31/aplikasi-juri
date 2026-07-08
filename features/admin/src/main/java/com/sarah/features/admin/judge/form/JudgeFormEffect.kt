package com.sarah.features.admin.judge.form

import com.sarah.uikit.ui.component.SnackbarData

sealed class JudgeFormEffect {
    object NavigateBack : JudgeFormEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : JudgeFormEffect()
}