package com.sarah.features.onboarding.navigation

import android.content.Context
import android.content.Intent
import com.sarah.features.onboarding.OnboardingActivity
import com.sarah.navigation.OnboardingNavigation
import javax.inject.Inject

class OnboardingNavigationImpl @Inject constructor(): OnboardingNavigation {
    override fun navigateToOnboarding(context: Context): Intent {
        return Intent(context, OnboardingActivity::class.java)
    }
}