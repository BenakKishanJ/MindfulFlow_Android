# Technology Stack

**Analysis Date:** 2026-03-27

## Languages

**Primary:**
- Kotlin 2.0.21 - All application code (`app/src/main/java/com/example/mindfulflow/`)

**Secondary:**
- Groovy (Gradle DSL) - Build scripts use Kotlin DSL (`.gradle.kts`)

## Runtime

**Environment:**
- Android SDK
- `compileSdk`: 36 (release 36, minorApiLevel 1)
- `minSdk`: 26 (Android 8.0 Oreo)
- `targetSdk`: 36
- Java compatibility: Java 11

**Package Manager:**
- Gradle (via Gradle Wrapper)
- Version Catalog: `gradle/libs.versions.toml`

**Build System:**
- Android Gradle Plugin (AGP) 9.0.1
- Kotlin Compose Compiler Plugin 2.0.21

## Frameworks & UI

**Core UI:**
- Jetpack Compose (BOM 2025.07.00) - Primary UI toolkit
- Material 3 (`androidx.compose.material3`) - Design system
- Material Icons Extended - Icon set
- Compose Foundation 1.10.5 - Core UI primitives
- Material3 Adaptive Navigation Suite - Bottom navigation

**Navigation:**
- Jetpack Navigation Compose 2.8.0 - Screen routing via `NavHost`

**State Management:**
- Kotlin StateFlow / MutableStateFlow - ViewModel state holders
- `collectAsState()` - Compose state collection
- Lifecycle ViewModel Compose 2.10.0

**Lifecycle:**
- AndroidX Lifecycle Runtime KTX 2.10.0
- Lifecycle Service 2.8.0 - Foreground service base class

## Key Dependencies

**AI / Machine Learning:**
- Google Generative AI SDK 0.9.0 (`com.google.ai.client.generativeai`) - Gemini 2.5 Flash integration
- Google ML Kit Face Mesh Detection 16.0.0-beta2 - Real-time blink/eye tracking via front camera

**Firebase:**
- Firebase BOM 33.8.0 - Version-aligned Firebase platform
- Firebase Auth KTX - Email/password authentication
- Firebase Firestore KTX - Cloud NoSQL database (user profiles, app categories)

**Media:**
- AndroidX Media3 ExoPlayer 1.3.0 - Exercise video playback
- CameraX 1.4.0 (`core`, `camera2`, `lifecycle`, `view`) - Camera access for blink detection

**Data Persistence:**
- DataStore Preferences 1.1.1 - Local key-value storage (tracking state, app category cache)

**Markdown Rendering:**
- Multiplatform Markdown Renderer M3 0.24.0 (`com.mikepenz`)

**Charting (declared in catalog but NOT in app dependencies):**
- Vico Compose 1.15.0 - Chart library (defined in `libs.versions.toml` but not wired into `app/build.gradle.kts`)

## Configuration

**API Keys:**
- `GEMINI_API_KEY` - Read from `local.properties` at build time, injected as `BuildConfig.GEMINI_API_KEY`
- See: `app/build.gradle.kts` lines 31-32

**Firebase:**
- `google-services.json` present at `app/google-services.json`
- Google Services plugin 4.4.4 applied

**Build Features:**
- `compose = true` - Compose compiler enabled
- `buildConfig = true` - BuildConfig class generation enabled

**ProGuard:**
- `isMinifyEnabled = false` for release builds
- `proguard-rules.pro` present but likely default

## Platform Requirements

**Development:**
- Android Studio (recent, compatible with AGP 9.0.1)
- JDK 11+
- Android SDK 36
- Front camera required for blink detection features

**Runtime Permissions (AndroidManifest.xml):**
- `INTERNET` - Network access (Firebase, Gemini API)
- `CAMERA` - Blink detection via front camera
- `PACKAGE_USAGE_STATS` - App usage monitoring
- `QUERY_ALL_PACKAGES` - Listing installed apps
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_CAMERA` / `FOREGROUND_SERVICE_DATA_SYNC` - Background tracking
- `SYSTEM_ALERT_WINDOW` - Overlay bubble
- `POST_NOTIFICATIONS` - Notification channels
- `VIBRATE`, `WAKE_LOCK` - Device control

---

*Stack analysis: 2026-03-27*
