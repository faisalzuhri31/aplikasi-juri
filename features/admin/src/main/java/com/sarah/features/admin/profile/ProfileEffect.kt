package com.sarah.features.admin.profile

sealed interface ProfileEffect {
    data object NavigateToLogin : ProfileEffect
}