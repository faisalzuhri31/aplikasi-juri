package com.sarah.features.coordinator.navigation

import android.content.Context
import android.content.Intent
import com.sarah.features.coordinator.CoordinatorActivity
import com.sarah.navigation.CoordinatorNavigation
import javax.inject.Inject

class CoordinatorNavigationImpl @Inject constructor(): CoordinatorNavigation {
    override fun navigateToCoordinator(context: Context): Intent {
        return Intent(context, CoordinatorActivity::class.java)
    }
}