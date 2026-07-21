package com.sarah.features.admin.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.SignOutUseCase
import com.sarah.uikit.util.cancelAllListenersAndSignOut
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val signOut: SignOutUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ProfileEffect>()
    val effect = _effect.asSharedFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val user = getCurrentUser()
            user?.let { u ->
                _state.update {
                    it.copy(
                        displayName = u.displayName,
                        role = u.role.name,
                        email = u.email,
                        username = u.username,
                        isActive = u.isActive,
                        judgeNumber = u.judgeNumber,
                        expertise = u.expertise
                    )
                }
            }
        }
    }

    fun onEvent(event: ProfileAdminEvent) {
        when (event) {
            is ProfileAdminEvent.OnLogoutClick -> onLogoutClick()
        }
    }

    private fun onLogoutClick() {
        viewModelScope.launch {
            cancelAllListenersAndSignOut { signOut() }
            _effect.emit(ProfileEffect.NavigateToLogin)
        }
    }
}
