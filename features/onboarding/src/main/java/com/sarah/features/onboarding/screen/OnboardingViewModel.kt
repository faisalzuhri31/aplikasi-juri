package com.sarah.features.onboarding.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.SetOnboardingCompleteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val setOnboardingComplete: SetOnboardingCompleteUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<OnboardingEffect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            is OnboardingEvent.OnNextClick -> {
                val currentState = _state.value
                if (currentState.currentPage < currentState.pages.size - 1) {
                    _state.update { it.copy(currentPage = it.currentPage + 1) }
                } else {
                    completeOnboarding()
                }
            }
            is OnboardingEvent.OnSkipClick -> {
                completeOnboarding()
            }
            is OnboardingEvent.OnPageChange -> {
                _state.update { it.copy(currentPage = event.page) }
            }
        }
    }

    private fun completeOnboarding() {
        viewModelScope.launch {
            setOnboardingComplete()
            _effect.emit(OnboardingEffect.NavigateToLogin)
        }
    }
}

sealed interface OnboardingEffect {
    data object NavigateToLogin : OnboardingEffect
}
