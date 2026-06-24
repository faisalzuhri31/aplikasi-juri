package com.sarah.features.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.features.onboarding.data.OnboardingPages
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor() : ViewModel() {
    
    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()
    
    private val _onboardingCompleted = MutableStateFlow(false)
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()
    
    val pages = OnboardingPages.pages
    val totalPages = pages.size
    
    fun nextPage() {
        viewModelScope.launch {
            if (_currentPage.value < totalPages - 1) {
                _currentPage.value += 1
            } else {
                completeOnboarding()
            }
        }
    }
    
    fun previousPage() {
        viewModelScope.launch {
            if (_currentPage.value > 0) {
                _currentPage.value -= 1
            }
        }
    }
    
    fun goToPage(page: Int) {
        viewModelScope.launch {
            if (page in 0 until totalPages) {
                _currentPage.value = page
            }
        }
    }
    
    fun completeOnboarding() {
        viewModelScope.launch {
            _onboardingCompleted.value = true
            saveOnboardingStatus()
        }
    }
    
    private fun saveOnboardingStatus() {
        // TODO: Implement persistence using SharedPreferences or DataStore
    }
}
