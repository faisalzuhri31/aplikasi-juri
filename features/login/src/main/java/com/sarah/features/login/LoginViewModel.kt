package com.sarah.features.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.sarah.domain.enum.UserRole
import com.sarah.domain.enum.ValidationField
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.SignInUseCase
import com.sarah.features.login.LoginUiState
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state get() = _state.asStateFlow()

    private val _effect = MutableSharedFlow<LoginEffect>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect = _effect.asSharedFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.OnUsername -> {
                _state.update {
                    it.copy(
                        username = event.username,
                        usernameError = null,
                    )
                }
            }

            is LoginEvent.OnPassword -> {
                _state.update {
                    it.copy(
                        password = event.password,
                        passwordError = null
                    )
                }
            }

            is LoginEvent.OnPasswordVisible -> {
                _state.update {
                    it.copy(isPasswordVisible = event.isPasswordVisible)
                }
            }

            is LoginEvent.OnLogin -> onLogin()
        }
    }

    fun onLogin() {
        if (_state.value.isLoading) return
        _state.update {
            it.copy(isLoading = true)
        }

        viewModelScope.launch {
            val state = _state.value
            when (val result = signInUseCase(state.username, state.password)) {
                is AppResult.Success -> {
                    // TODO: remove debug log
                    android.util.Log.d("FLOW_DEBUG", "Login sukses. UID: ${com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid}")
                    android.util.Log.d("FLOW_DEBUG", "FirebaseApp project_id: ${com.google.firebase.FirebaseApp.getInstance().options.projectId}")
                    _state.update {
                        it.copy(isLoading = false)
                    }

                    _effect.emit(
                        LoginEffect.ShowSnackbar(
                            SnackbarData(
                                message = "Login berhasil",
                                type = SnackbarType.SUCCESS,
                            )
                        )
                    )

                    val destination = when (result.data.role) {
                        UserRole.ADMIN -> LoginEffect.NavigateToDashboardAdmin
                        UserRole.JUDGE -> LoginEffect.NavigateToDashboardJudge
                        UserRole.COORDINATOR -> LoginEffect.NavigateToDashboardCoordinator
                    }

                    _effect.emit(destination)
                }

                is AppResult.Error.Validation -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            usernameError = result.message.takeIf { result.field == ValidationField.USERNAME },
                            passwordError = result.message.takeIf { result.field == ValidationField.PASSWORD },
                        )
                    }
                }

                is AppResult.Error.Remote -> {
                    _state.update {
                        it.copy(isLoading = false)
                    }
                    _effect.emit(
                        LoginEffect.ShowSnackbar(
                            SnackbarData(
                                message = result.message,
                                type = SnackbarType.ERROR
                            )
                        )
                    )
                }
            }
        }
    }
}