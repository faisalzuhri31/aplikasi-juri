package com.sarah.features.coordinator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CoordinatorViewModel @Inject constructor(
    private val signOut: SignOutUseCase,
) : ViewModel() {

    private val _effect = MutableSharedFlow<CoordinatorEffect>()
    val effect = _effect.asSharedFlow()

    fun logout() {
        viewModelScope.launch {
            signOut()
            _effect.emit(CoordinatorEffect.NavigateToLogin)
        }
    }
}

sealed interface CoordinatorEffect {
    data object NavigateToLogin : CoordinatorEffect
}
