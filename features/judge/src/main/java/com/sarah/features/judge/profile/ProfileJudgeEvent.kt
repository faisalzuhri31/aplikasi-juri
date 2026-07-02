package com.sarah.features.judge.profile

sealed class ProfileJudgeEvent {
    data object OnLogoutClick : ProfileJudgeEvent()
}
