# INTEGRATION GUIDE - Fitur Onboarding

## Panduan Integrasi Fitur Onboarding

### 1. Menampilkan Onboarding pada First Launch

#### Di SplashActivity atau MainActivity:

```kotlin
import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if onboarding sudah selesai
        val prefs = getSharedPreferences("onboarding_prefs", MODE_PRIVATE)
        val isOnboardingCompleted = prefs.getBoolean("onboarding_completed", false)
        
        if (!isOnboardingCompleted) {
            // Tampilkan onboarding
            val intent = Intent(this, OnboardingActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            // Lanjut ke login atau main app
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
```

### 2. Update AndroidManifest.xml (Optional)

Jika Anda ingin membuat OnboardingActivity sebagai launcher alternatif:

```xml
<activity
    android:name="com.sarah.features.onboarding.presentation.OnboardingActivity"
    android:exported="true"
    android:theme="@style/Theme.AplikasiJuri">
    <!-- Hanya tambahkan jika ingin sebagai launcher -->
</activity>
```

### 3. Menggunakan OnboardingPreferences

Dalam ViewModel atau Activity:

```kotlin
// Inject OnboardingPreferences
@Inject
lateinit var onboardingPrefs: OnboardingPreferences

// Simpan status
onboardingPrefs.setOnboardingCompleted(true)

// Cek status
if (onboardingPrefs.isOnboardingCompleted()) {
    // User sudah pernah melihat onboarding
}
```

### 4. Navigation Flow yang Disarankan

```
App Launch
    ↓
Splash Screen
    ↓
Check Onboarding Status
    ├─ Not Completed → Onboarding Screen → Completed ✓
    │                                           ↓
    └─ Completed → Login Screen → Main App
```

### 5. Kustomisasi Halaman Onboarding

Edit file `OnboardingPages.kt`:

```kotlin
OnboardingPageData(
    id = 0,
    title = "Selamat Datang",
    description = "Deskripsi halaman 1",
    icon = "👋"
),
OnboardingPageData(
    id = 1,
    title = "Fitur Utama",
    description = "Deskripsi halaman 2",
    icon = "⭐"
),
// ... tambah lebih banyak halaman sesuai kebutuhan
```

### 6. Menambah Komponen UI Custom

Edit `OnboardingScreen.kt` untuk menambah UI components:

```kotlin
@Composable
fun OnboardingPage(page: Int, viewModel: OnboardingViewModel) {
    // ... existing code ...
    
    // Tambahkan komponen custom
    Button(
        onClick = { /* action */ },
        modifier = Modifier.padding(top = 16.dp)
    ) {
        Text("Custom Button")
    }
}
```

### 7. Tracking & Analytics (Optional)

Tambahkan di OnboardingViewModel untuk tracking:

```kotlin
fun trackPageView(page: Int) {
    // Firebase Analytics atau custom tracking
    // Analytics.logEvent("onboarding_page_view", bundleOf("page" to page))
}

fun trackOnboardingCompleted() {
    // Analytics.logEvent("onboarding_completed", null)
}
```

### 8. Testing Integration

```bash
# Build project
./gradlew build

# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest

# Run onboarding feature tests specifically
./gradlew :features:onboarding:test
./gradlew :features:onboarding:connectedAndroidTest
```

## Troubleshooting

### Error: "OnboardingActivity not found"
- Pastikan modul onboarding sudah ditambahkan di `settings.gradle.kts`
- Pastikan dependency sudah ditambahkan di `app/build.gradle.kts`

### Gradle Build Error
- Clean build: `./gradlew clean build`
- Invalidate cache: `./gradlew cleanBuildCache`

### Compose Preview Not Working
- Pastikan Compose preview dependencies sudah di-install
- Restart Android Studio

## Best Practices

1. **State Management**: Gunakan ViewModel untuk manage state onboarding
2. **Persistence**: Simpan status onboarding di SharedPreferences atau DataStore
3. **Error Handling**: Tambahkan error handling untuk navigation
4. **Testing**: Test navigation flow dan state changes
5. **Performance**: Pastikan halaman onboarding tidak terlalu berat (file size, images)
6. **Localization**: Pertimbangkan multi-language support untuk onboarding

## Resources

- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Hilt Dependency Injection](https://developer.android.com/training/dependency-injection/hilt-android)
- [Android ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)

