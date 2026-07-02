package com.sarah.navigation

import android.content.Context
import android.content.Intent

interface LoginNavigation {
    fun navigateToLogin(context: Context) : Intent
}