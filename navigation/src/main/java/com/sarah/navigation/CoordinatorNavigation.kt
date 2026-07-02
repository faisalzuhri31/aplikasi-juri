package com.sarah.navigation

import android.content.Context
import android.content.Intent

interface CoordinatorNavigation {
    fun navigateToCoordinator(context: Context): Intent
}