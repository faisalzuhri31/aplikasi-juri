package com.sarah.features.login.navigation

import android.content.Context
import android.content.Intent
import com.sarah.features.login.LoginActivity
import com.sarah.navigation.LoginNavigation
import javax.inject.Inject

class LoginNavigationImpl @Inject constructor(): LoginNavigation {
    override fun navigateToLogin(context: Context): Intent {
        return Intent(context, LoginActivity::class.java)
    }
}