package com.sarah.navigation

import android.content.Context
import android.content.Intent

interface OnboardingNavigation {
    fun navigateToOnboarding(context: Context): Intent
}
