package com.sarah.features.coordinator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sarah.navigation.LoginNavigation
import com.sarah.uikit.ui.theme.JuriAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CoordinatorActivity : ComponentActivity() {

    @Inject
    lateinit var loginNavigation: LoginNavigation

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JuriAppTheme {
                CoordinatorHost()
            }
        }
    }

    internal fun navigateToLogin() {
        val intent = loginNavigation.navigateToLogin(this).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
