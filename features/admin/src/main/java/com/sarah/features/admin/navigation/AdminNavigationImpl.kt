package com.sarah.features.admin.navigation

import android.content.Context
import android.content.Intent
import com.sarah.features.admin.AdminActivity
import com.sarah.navigation.AdminNavigation
import javax.inject.Inject

class AdminNavigationImpl @Inject constructor() : AdminNavigation {
    override fun navigateToJudgeActivity(context: Context): Intent {
        return Intent(context, AdminActivity::class.java)
    }
}