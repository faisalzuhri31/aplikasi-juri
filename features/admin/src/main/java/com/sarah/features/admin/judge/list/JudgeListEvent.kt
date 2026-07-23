package com.sarah.features.admin.judge.list

sealed class JudgeListEvent {
    object OnAddClick : JudgeListEvent()
    data class OnJudgeClick(val uid: String) : JudgeListEvent()
    data class OnDeleteClick(val uid: String, val username: String) : JudgeListEvent()
}
