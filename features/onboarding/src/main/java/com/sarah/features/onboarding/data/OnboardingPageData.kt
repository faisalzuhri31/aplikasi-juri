package com.sarah.features.onboarding.data

data class OnboardingPageData(
    val id: Int,
    val title: String,
    val description: String,
    val icon: String
)

object OnboardingPages {
    val pages = listOf(
        OnboardingPageData(
            id = 0,
            title = "Welcome to Aplikasi Juri",
            description = "Sistem manajemen data juri yang komprehensif dan mudah digunakan",
            icon = "👋"
        ),
        OnboardingPageData(
            id = 1,
            title = "Kelola Data Juri",
            description = "Catat dan kelola informasi juri dengan efisien",
            icon = "📋"
        ),
        OnboardingPageData(
            id = 2,
            title = "Siap Memulai",
            description = "Anda sudah siap untuk menggunakan aplikasi ini",
            icon = "🚀"
        )
    )
}
