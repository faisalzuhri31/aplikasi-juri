package com.sarah.features.judge.profile

sealed interface ProfileJudgeEffect {
    data object NavigateToLogin : ProfileJudgeEffect
}