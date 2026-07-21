package com.sarah.features.login

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sarah.features.login.screen.LoginScreen
import com.sarah.navigation.AdminNavigation
import com.sarah.navigation.CoordinatorNavigation
import com.sarah.navigation.JudgeNavigation
import com.sarah.uikit.ui.component.JuriSnackbarHostState
import com.sarah.uikit.ui.component.rememberJuriSnackbarHostState
import com.sarah.uikit.ui.theme.JuriAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : ComponentActivity() {

    @Inject
    lateinit var adminNavigation: AdminNavigation

    @Inject
    lateinit var coordinatorNavigation: CoordinatorNavigation

    @Inject
    lateinit var judgeNavigation: JudgeNavigation

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: LoginViewModel = viewModel()
            val focusManager = LocalFocusManager.current
            val state by viewModel.state.collectAsStateWithLifecycle()
            val snackbarHostState = rememberJuriSnackbarHostState()

            JuriAppTheme {
                LoginScreen(
                    state = state,
                    event = viewModel::onEvent,
                    onUsernameIme = {
                        focusManager.moveFocus(FocusDirection.Down)
                    },
                    onPasswordIme = {
                        viewModel.onEvent(LoginEvent.OnLogin)
                        focusManager.clearFocus()
                    },
                    snackbarHostState = snackbarHostState,
                )
            }

            CollectEffect(viewModel.effect, snackbarHostState)
        }
    }

    @Composable
    private fun CollectEffect(
        effect: Flow<LoginEffect>,
        snackbarHostState: JuriSnackbarHostState
    ) {
        val lifecycleOwner = LocalLifecycleOwner.current

        LaunchedEffect(effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    effect.collect { event ->
                        when (event) {
                            is LoginEffect.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(data = event.snackbar)
                            }
                            LoginEffect.NavigateToDashboardAdmin -> {
                                val intent = adminNavigation.navigateToJudgeActivity(context = this@LoginActivity)
                                startActivity(intent)
                            }
                            LoginEffect.NavigateToDashboardCoordinator -> {
                                val intent = coordinatorNavigation.navigateToCoordinator(context = this@LoginActivity)
                                startActivity(intent)
                            }
                            LoginEffect.NavigateToDashboardJudge -> {
                                val intent = judgeNavigation.navigateToGroupSelection(context = this@LoginActivity)
                                startActivity(intent)
                            }
                        }
                    }
                }
            }
        }
    }
}