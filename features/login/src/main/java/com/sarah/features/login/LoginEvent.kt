package com.sarah.features.login

sealed class LoginEvent {
    data class OnUsername(val username: String) : LoginEvent()
    data class OnPassword(val password: String) : LoginEvent()
    data class OnPasswordVisible(val isPasswordVisible: Boolean) : LoginEvent()
    data object OnLogin : LoginEvent()
}