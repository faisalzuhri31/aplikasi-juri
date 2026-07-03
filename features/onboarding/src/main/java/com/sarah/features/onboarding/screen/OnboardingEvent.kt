package com.sarah.features.onboarding.screen

sealed class OnboardingEvent {
    data object OnNextClick : OnboardingEvent()
    data object OnSkipClick : OnboardingEvent()
    data class OnPageChange(val page: Int) : OnboardingEvent()
}
