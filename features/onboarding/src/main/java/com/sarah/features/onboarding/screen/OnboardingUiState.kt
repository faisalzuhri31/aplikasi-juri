package com.sarah.features.onboarding.screen

import com.sarah.features.onboarding.R

data class OnboardingUiState(
    val currentPage: Int = 0,
    val pages: List<OnboardingPage> = listOf(
        OnboardingPage(
            title = "Selamat Datang",
            description = "Aplikasi Penilaian Juri untuk mempermudah proses penilaian kompetisi.",
            imageRes = R.drawable.illustration_welcome // Placeholder for image
        ),
        OnboardingPage(
            title = "Penilaian Real-time",
            description = "Berikan nilai secara langsung dan efisien kepada setiap peserta.",
            imageRes = R.drawable.illustration_vote
        ),
        OnboardingPage(
            title = "Manajemen Mudah",
            description = "Kelola data juri, peserta, dan gerakan dalam satu aplikasi.",
            imageRes = R.drawable.illustration_management
        )
    )
)

data class OnboardingPage(
    val title: String,
    val description: String,
    val imageRes: Int?
)
