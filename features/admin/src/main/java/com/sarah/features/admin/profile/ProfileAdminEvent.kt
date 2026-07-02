package com.sarah.features.admin.profile

sealed class ProfileAdminEvent {
    data object OnLogoutClick : ProfileAdminEvent()
}