package com.sarah.features.judge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JudgeViewModel @Inject constructor(
    private val signOut: SignOutUseCase,
) : ViewModel() {

    private val _effect = MutableSharedFlow<JudgeEffect>()
    val effect = _effect.asSharedFlow()

    fun logout() {
        viewModelScope.launch {
            signOut()
            _effect.emit(JudgeEffect.NavigateToLogin)
        }
    }
}

sealed interface JudgeEffect {
    data object NavigateToLogin : JudgeEffect
}
