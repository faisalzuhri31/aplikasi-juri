package com.sarah.features.judge.navigation

import android.content.Context
import android.content.Intent
import com.sarah.features.judge.JudgeActivity
import com.sarah.navigation.JudgeNavigation
import javax.inject.Inject

class JudgeNavigationImpl @Inject constructor(): JudgeNavigation {
    override fun navigateToGroupSelection(context: Context): Intent {
        return Intent(context, JudgeActivity::class.java)
    }
}