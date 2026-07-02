package com.sarah.features.admin.judge.list

import com.sarah.domain.model.User
import com.sarah.uikit.ui.component.SnackbarData

data class JudgeListUiState(
    val judges: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val snackbar: SnackbarData? = null,
)