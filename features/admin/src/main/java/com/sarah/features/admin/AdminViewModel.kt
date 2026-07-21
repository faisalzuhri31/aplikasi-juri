package com.sarah.features.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.SignOutUseCase
import com.sarah.uikit.util.cancelAllListenersAndSignOut
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val signOut: SignOutUseCase,
) : ViewModel() {

    private val _effect = MutableSharedFlow<AdminEffect>()
    val effect = _effect.asSharedFlow()

    fun logout() {
        viewModelScope.launch {
            cancelAllListenersAndSignOut { signOut() }
            _effect.emit(AdminEffect.NavigateToLogin)
        }
    }
}

sealed interface AdminEffect {
    data object NavigateToLogin : AdminEffect
}
