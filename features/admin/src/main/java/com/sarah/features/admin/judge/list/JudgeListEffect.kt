package com.sarah.features.admin.judge.list

import com.sarah.uikit.ui.component.SnackbarData

sealed class JudgeListEffect {
    data class NavigateToEdit(val uid: String) : JudgeListEffect()
    object NavigateToCreate : JudgeListEffect()
    data class ShowSnackbar(val snackbar: SnackbarData) : JudgeListEffect()
}