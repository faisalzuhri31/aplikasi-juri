package com.sarah.features.admin.judge.form

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.CreateJudgeUseCase
import com.sarah.domain.usecase.ObserveJudgesUseCase
import com.sarah.domain.usecase.UpdateJudgeUseCase
import com.sarah.features.admin.judge.enum.JudgeFormMode
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import com.sarah.uikit.util.ImageCompressionUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JudgeFormViewModel @Inject constructor(
    application: Application,
    private val createJudge: CreateJudgeUseCase,
    private val updateJudge: UpdateJudgeUseCase,
    private val observeJudges: ObserveJudgesUseCase,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(JudgeFormUiState())
    val state: StateFlow<JudgeFormUiState> = _state.asStateFlow()

    private val _effect = Channel<JudgeFormEffect>(Channel.BUFFERED)

    val effect get() = _effect.receiveAsFlow()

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
                    expertise = judge.expertise,
                    judgeNumber = judge.judgeNumber,
                    isActive = judge.isActive,
                    photoBase64 = judge.photoBase64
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
            is JudgeFormEvent.OnPhotoSelected -> onPhotoSelected(uri = event.uri)
        }
    }

    fun onDisplayNameChange(value: String) {
        _state.update { it.copy(displayName = value, displayNameError = null) }
    }

    fun onUsernameChange(value: String) {
        _state.update { it.copy(username = value, usernameError = null) }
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

    fun onPhotoSelected(uri: Uri?) {
        if (uri == null) {
            _state.update { it.copy(selectedPhotoUri = null, photoBase64 = null) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loadingMessage = "Memproses foto...") }
            try {
                val base64 = ImageCompressionUtils.compressAndEncodeToBase64(
                    context = getApplication(),
                    uri = uri,
                    maxWidth = 512,
                    maxHeight = 512,
                    targetSizeBytes = 100 * 1024
                )

                if (base64 != null) {
                    _state.update { it.copy(selectedPhotoUri = uri, photoBase64 = base64, isLoading = false, loadingMessage = null) }
                } else {
                    _state.update { it.copy(isLoading = false, loadingMessage = null) }
                    showError("Gagal memproses foto")
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, loadingMessage = null) }
                showError("Error memproses foto: ${e.localizedMessage}")
            }
        }
    }

    fun onNavigateBack() = viewModelScope.launch {
        _effect.trySend(JudgeFormEffect.NavigateBack)
    }

    private fun showError(message: String) {
        _effect.trySend(
            JudgeFormEffect.ShowSnackbar(
                SnackbarData(message = message, type = SnackbarType.ERROR)
            )
        )
    }

    fun onSaveClick() {
        val state = _state.value
        if (state.isLoading) return

        if (state.photoBase64 == null && state.mode == JudgeFormMode.CREATE) {
            showError("Foto profil wajib diupload")
            return
        }

        _state.update { it.copy(isLoading = true, loadingMessage = "Sedang menyimpan...") }

        viewModelScope.launch {
            val result: AppResult<Unit> = when (state.mode) {
                JudgeFormMode.CREATE -> {
                    val createResponse = createJudge(
                        username = state.username,
                        password = state.password,
                        displayName = state.displayName,
                        judgeNumber = state.judgeNumber,
                        expertise = state.expertise,
                        photoBase64 = state.photoBase64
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
                        displayName = state.displayName,
                        judgeNumber = state.judgeNumber,
                        expertise = state.expertise,
                        isActive = state.isActive,
                        photoBase64 = state.photoBase64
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
                    _state.update { it.copy(isLoading = false, loadingMessage = null) }
                    _effect.trySend(JudgeFormEffect.NavigateBack)
                }

                is AppResult.Error -> {
                    val errorMessage = when (result) {
                        is AppResult.Error.Validation -> result.message
                        is AppResult.Error.Remote -> result.message
                    }

                    _state.update {
                        it.copy(isLoading = false, loadingMessage = null)
                    }

                    _effect.trySend(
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