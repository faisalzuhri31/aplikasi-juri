package com.sarah.features.onboarding.data

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OnboardingPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    fun setOnboardingCompleted(completed: Boolean) {
        sharedPreferences.edit().putBoolean(PREF_ONBOARDING_COMPLETED, completed).apply()
    }
    
    fun isOnboardingCompleted(): Boolean {
        return sharedPreferences.getBoolean(PREF_ONBOARDING_COMPLETED, false)
    }
    
    fun getCurrentPage(): Int {
        return sharedPreferences.getInt(PREF_CURRENT_PAGE, 0)
    }
    
    fun setCurrentPage(page: Int) {
        sharedPreferences.edit().putInt(PREF_CURRENT_PAGE, page).apply()
    }
    
    companion object {
        private const val PREFS_NAME = "onboarding_prefs"
        private const val PREF_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val PREF_CURRENT_PAGE = "current_page"
    }
}
