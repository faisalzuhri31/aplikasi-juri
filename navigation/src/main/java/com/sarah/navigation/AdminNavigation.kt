package com.sarah.navigation

import android.content.Context
import android.content.Intent

interface AdminNavigation {
    fun navigateToJudgeActivity(context: Context): Intent
}