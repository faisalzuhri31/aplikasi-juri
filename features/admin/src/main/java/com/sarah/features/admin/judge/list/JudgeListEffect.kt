package com.sarah.features.admin.judge.list

sealed class JudgeListEffect {
    data class NavigateToEdit(val uid: String) : JudgeListEffect()
    object NavigateToCreate : JudgeListEffect()
}