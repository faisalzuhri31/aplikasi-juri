package com.sarah.features.onboarding

# Fitur Onboarding - Aplikasi Juri

## Deskripsi
Fitur onboarding menyediakan pengalaman pengenalan aplikasi yang interaktif untuk pengguna baru. Dengan tampilan yang menarik dan mudah dipahami, fitur ini membantu pengguna memahami fungsi-fungsi utama aplikasi.

## Fitur Utama
- ✅ **Pager dengan Transisi Smooth** - Navigasi antar halaman onboarding yang halus
- ✅ **ViewModel untuk State Management** - Mengelola state halaman menggunakan Jetpack ViewModel
- ✅ **Hilt Dependency Injection** - Integrasi dengan Hilt untuk manajemen dependency
- ✅ **Jetpack Compose UI** - UI modern dan responsif menggunakan Compose
- ✅ **Skip Option** - Pengguna dapat melewati onboarding jika diinginkan
- ✅ **Indikator Halaman** - Visual indicator untuk menunjukkan posisi pengguna

## Struktur File
```
features/onboarding/
├── src/main/
│   ├── AndroidManifest.xml
│   └── java/com/sarah/features/onboarding/
│       ├── data/
│       │   └── OnboardingPageData.kt
│       └── presentation/
│           ├── OnboardingActivity.kt
│           ├── OnboardingViewModel.kt
│           └── OnboardingScreen.kt
├── build.gradle.kts
├── consumer-rules.pro
└── proguard-rules.pro
```

## Cara Menggunakan

### 1. Menambahkan OnboardingActivity ke Navigation Flow
Di dalam `SplashActivity` atau tempat Anda mengarahkan pengguna, tambahkan:

```kotlin
val intent = Intent(this, OnboardingActivity::class.java)
startActivity(intent)
```

### 2. Mengintegrasikan dengan Application Flow
Onboarding biasanya ditampilkan setelah splash screen pada first launch:

```kotlin
// Di SplashActivity atau MainActivity
if (isFirstLaunch()) {
    startActivity(Intent(this, OnboardingActivity::class.java))
} else {
    // Navigate to main app or login
}
```

### 3. Menyimpan Status Onboarding (Optional)
Untuk menyimpan bahwa pengguna sudah menyelesaikan onboarding, Anda dapat menggunakan SharedPreferences atau DataStore:

```kotlin
// Tambahkan di OnboardingViewModel
private fun saveOnboardingStatus() {
    // Simpan ke SharedPreferences atau DataStore
}
```

## Kustomisasi

### Menambah Halaman Onboarding Baru
Edit file `OnboardingPages.kt`:

```kotlin
OnboardingPageData(
    id = 3,
    title = "Halaman Baru",
    description = "Deskripsi halaman baru",
    icon = "🎉"
)
```

### Mengubah Jumlah Halaman
Update `totalPages` di `OnboardingViewModel.kt`:

```kotlin
val totalPages = 4  // Ubah sesuai kebutuhan
```

### Kustomisasi UI
Edit `OnboardingScreen.kt` untuk mengubah layout, warna, atau animasi sesuai kebutuhan desain Anda.

## Dependencies
- **Jetpack Compose** - UI framework
- **Hilt** - Dependency injection
- **Lifecycle ViewModel** - State management
- **Kotlin Coroutines** - Async operations

## Testing
Fitur ini dilengkapi dengan unit test dan instrumented test. Jalankan dengan:

```bash
./gradlew test                    # Unit tests
./gradlew connectedAndroidTest   # Instrumented tests
```

## Next Steps
1. Integrasikan dengan navigation system aplikasi
2. Tambahkan data persistence untuk status onboarding
3. Kustomisasi halaman sesuai kebutuhan bisnis
4. Tambahkan analytics untuk tracking user engagement

