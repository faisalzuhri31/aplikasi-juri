package com.sarah.features.admin.judge.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.CreateJudgeUseCase
import com.sarah.domain.usecase.ObserveJudgesUseCase
import com.sarah.domain.usecase.UpdateJudgeUseCase
import com.sarah.features.admin.judge.enum.JudgeFormMode
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JudgeFormViewModel @Inject constructor(
    private val createJudge: CreateJudgeUseCase,
    private val updateJudge: UpdateJudgeUseCase,
    private val observeJudges: ObserveJudgesUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(JudgeFormUiState())
    val state: StateFlow<JudgeFormUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<JudgeFormEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val effect get() = _effect.asSharedFlow()

    private val uid: String? = savedStateHandle.toRoute<JudgeFormNavigation>().uid

    init {
        uid?.let { loadJudge(it) }
    }

    private fun loadJudge(uid: String) {
        viewModelScope.launch {
            val judge = observeJudges().first().find { it.uid == uid } ?: return@launch
            _state.update {
                it.copy(
                    mode = JudgeFormMode.EDIT,
                    uid = judge.uid,
                    displayName = judge.displayName,
                    username = judge.username,
                    email = judge.email,
                    expertise = judge.expertise,
                    judgeNumber = judge.judgeNumber,
                    isActive = judge.isActive,
                )
            }
        }
    }

    fun onEvent(event: JudgeFormEvent) {
        when (event) {
            is JudgeFormEvent.OnDisplayNameChange -> onDisplayNameChange(value = event.displayName)
            is JudgeFormEvent.OnExpertiseChange -> onExpertiseChange(value = event.expertise)
            is JudgeFormEvent.OnIsActiveChange -> onIsActiveChange(value = event.isActive)
            is JudgeFormEvent.OnJudgeNumberChange -> onJudgeNumberChange(value = event.judgeNumber)
            is JudgeFormEvent.OnPasswordChange -> onPasswordChange(value = event.password)
            is JudgeFormEvent.OnSaveClick -> onSaveClick()
            is JudgeFormEvent.OnNavigateBack -> onNavigateBack()
            is JudgeFormEvent.OnTogglePasswordVisibility -> onTogglePasswordVisibility()
            is JudgeFormEvent.OnUsernameChange -> onUsernameChange(value = event.username)
            is JudgeFormEvent.OnEmailChange -> onEmailChange(value = event.email)
        }
    }

    fun onDisplayNameChange(value: String) {
        _state.update { it.copy(displayName = value, displayNameError = null) }
    }

    fun onUsernameChange(value: String) {
        _state.update { it.copy(username = value, usernameError = null) }
    }

    fun onEmailChange(value: String) {
        _state.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _state.update { it.copy(password = value, passwordError = null) }
    }

    fun onExpertiseChange(value: String) {
        _state.update { it.copy(expertise = value) }
    }

    fun onJudgeNumberChange(value: Int) {
        _state.update { it.copy(judgeNumber = value) }
    }

    fun onIsActiveChange(value: Boolean) {
        _state.update { it.copy(isActive = value) }
    }

    fun onTogglePasswordVisibility() {
        _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onNavigateBack() = viewModelScope.launch {
        _effect.emit(JudgeFormEffect.NavigateBack)
    }

    fun onSaveClick() {
        val state = _state.value
        if (state.isLoading) return

        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val result: AppResult<Unit> = when (state.mode) {
                JudgeFormMode.CREATE -> {
                    val createResponse = createJudge(
                        username = state.username,
                        email = state.email,
                        password = state.password,
                        displayName = state.displayName,
                        judgeNumber = state.judgeNumber,
                        expertise = state.expertise,
                    )

                    when (createResponse) {
                        is AppResult.Success -> AppResult.Success(Unit)
                        is AppResult.Error.Validation -> createResponse
                        is AppResult.Error.Remote -> createResponse
                    }
                }

                JudgeFormMode.EDIT -> {
                    val updateResponse = updateJudge(
                        uid = state.uid,
                        username = state.username,
                        email = state.email,
                        displayName = state.displayName,
                        judgeNumber = state.judgeNumber,
                        expertise = state.expertise,
                        isActive = state.isActive,
                    )

                    when (updateResponse) {
                        is AppResult.Success -> AppResult.Success(Unit)
                        is AppResult.Error.Validation -> updateResponse
                        is AppResult.Error.Remote -> updateResponse
                    }
                }
            }

            when (result) {
                is AppResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _effect.emit(JudgeFormEffect.NavigateBack)
                }

                is AppResult.Error -> {
                    val errorMessage = when (result) {
                        is AppResult.Error.Validation -> result.message
                        is AppResult.Error.Remote -> result.message
                    }

                    _state.update {
                        it.copy(isLoading = false)
                    }

                    _effect.emit(
                        JudgeFormEffect.ShowSnackbar(
                            SnackbarData(
                                message = errorMessage,
                                type = SnackbarType.ERROR,
                            )
                        )
                    )
                }
            }
        }
    }
}