# Stack Research

**Domain:** Android digital wellbeing app (enhancement)
**Researched:** 2026-03-29
**Confidence:** HIGH

## What Already Exists (Do NOT Re-add)

The app already has: Kotlin 2.0.21, Jetpack Compose (BOM 2025.07.00), Material 3, Firebase BOM 33.8.0 (Auth + Firestore), CameraX 1.4.0, ML Kit Face Mesh 16.0.0-beta2, Google Generative AI SDK 0.9.0 (Gemini), DataStore 1.1.1, ExoPlayer (Media3 1.3.0), Navigation Compose 2.8.0, Markdown Renderer 0.24.0.

This research focuses on what's **missing** for the active requirements: analytics charts, onboarding, haptic feedback, AI recommendation engine, animations, background scheduling, and dependency injection.

---

## Recommended Stack

### Core Additions

| Technology | Version | Purpose | Why Recommended |
|------------|---------|---------|-----------------|
| **Vico Compose** | `3.0.3` | Historical trend charts (daily/weekly/monthly) | Already declared in catalog at v1.15.0 (very outdated). v3.0.0 was a major rewrite — unified Compose Multiplatform module, improved performance, added pie charts in v3.1.0-alpha. Native Compose, no View system dependency. The best-maintained Compose chart library (3k stars, active March 2026). |
| **Lottie Compose** | `6.7.1` | Lightweight reward animations & onboarding visuals | 35.6k stars, Airbnb-maintained. Perfect for the "lightweight reward feedback" requirement — animated checkmarks, progress celebrations, breathing exercises. Vector-based, tiny file sizes vs video. Compose-native API via `LottieAnimation` composable. |
| **AndroidX Haptics** | Built-in (API 26+) | Haptic feedback for overlay nudges & interventions | No library needed. `LocalHapticFeedback.current` gives Compose-native haptic access. `VibrationEffect.createPrebaked()` for standard effects (tick, click, heavy click). `VibrationEffect.Composition` (API 30+) for custom patterns. App's minSdk 26 = full access. |
| **HorizontalPager** | Built-in (Foundation 1.10.5) | Onboarding screen flow | Already have `androidx.compose.foundation` in dependencies. `HorizontalPager` + `PagerState` is the standard 2025-2026 way to build onboarding in Compose. No third-party library needed. |
| **WorkManager** | `2.10.0` | Scheduled analytics aggregation & daily reset tasks | Google's official solution for deferrable background work. Use for: daily screen time summaries, weekly trend aggregation, scheduled notification checks. Replaces fragile manual timer logic. Lifecycle-aware, respects Doze mode. |
| **Hilt** | `2.54` | Dependency injection | App currently uses manual DI. As ViewModels, repositories, and services multiply (analytics, AI recommendations, onboarding), manual DI becomes unmaintainable. Hilt is Google's official recommendation, generates boilerplate, works seamlessly with Compose via `@HiltViewModel`. |

### Supporting Libraries

| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| **kotlinx-datetime** | `0.6.2` | Date/time handling for analytics | When building daily/weekly/monthly chart aggregations. Kotlin-first, no java.time desugaring needed on API 26+. |
| **Coil Compose** | `3.0.4` | Image loading (if exercise thumbnails or user avatars added) | Only if you add remote images. Already lightweight, Compose-native. Not needed for current scope. |
| **Compose Animation** | Built-in | Screen transitions, micro-interactions | `AnimatedContent`, `animateFloatAsState`, `AnimatedVisibility` — all in the Compose BOM already. Use for onboarding page transitions and reward feedback. |

---

## Installation

### Vico (upgrade from v1.15.0 to v3.0.3)

In `gradle/libs.versions.toml`:
```toml
[versions]
vico = "3.0.3"  # was "1.15.0"

[libraries]
# vico-core is REMOVED in v3 — merged into views module
# For Compose-only apps, use compose module:
vico-compose = { group = "com.patrykandpatrick.vico", name = "compose", version.ref = "vico" }
vico-compose-m3 = { group = "com.patrykandpatrick.vico", name = "compose-m3", version.ref = "vico" }
```

**Migration note:** v3.0.0 merged `core` into `views` and renamed `multiplatform` to `compose`. All `com.patrykandpatrick.vico.core` imports → `com.patrykandpatrick.vico.compose`. Remove `vico-core` dependency declaration. Vico 2 bug support ends July 31, 2026.

### Lottie Compose

In `gradle/libs.versions.toml`:
```toml
[versions]
lottie = "6.7.1"

[libraries]
lottie-compose = { group = "com.airbnb.android", name = "lottie-compose", version.ref = "lottie" }
```

In `app/build.gradle.kts`:
```kotlin
implementation(libs.lottie.compose)
```

### WorkManager

In `gradle/libs.versions.toml`:
```toml
[versions]
workRuntimeKtx = "2.10.0"

[libraries]
androidx-work-runtime-ktx = { group = "androidx.work", name = "work-runtime-ktx", version.ref = "workRuntimeKtx" }
```

### Hilt

In `gradle/libs.versions.toml`:
```toml
[versions]
hilt = "2.54"
hiltNavigationCompose = "1.2.0"

[libraries]
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hiltNavigationCompose" }

[plugins]
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

In project `build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.hilt) apply false
}
```

In `app/build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.kapt) // or ksp
}

dependencies {
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler) // or ksp
    implementation(libs.hilt.navigation.compose)
}
```

### kotlinx-datetime

In `gradle/libs.versions.toml`:
```toml
[versions]
kotlinxDatetime = "0.6.2"

[libraries]
kotlinx-datetime = { group = "org.jetbrains.kotlinx", name = "kotlinx-datetime", version.ref = "kotlinxDatetime" }
```

---

## Alternatives Considered

| Category | Recommended | Alternative | When to Use Alternative |
|----------|-------------|-------------|------------------------|
| Charts | Vico 3.0.3 | ComposeCharts (ehsannarmani) | If you need only simple bar/line/pie and want zero-config. Less maintained (859 stars, 35 open issues). |
| Charts | Vico 3.0.3 | AAChartCore-Kotlin | If you need advanced financial-style charts. Heavier dependency. |
| Animations | Lottie 6.7.1 | Raw Compose `AnimatedContent` | For simple transitions (fade, slide). Don't need Lottie for basic screen transitions. |
| DI | Hilt 2.54 | Koin 4.0 | Koin is simpler, no annotation processing, KMP-compatible. Use if project moves to KMP. For pure Android, Hilt has better Google integration. |
| DI | Hilt 2.54 | Keep manual DI | If app stays small (<5 ViewModels, <3 services). Manual DI is fine for current size but won't scale. |
| Background | WorkManager 2.10.0 | AlarmManager | AlarmManager for exact-time triggers (e.g., "remind at 9pm"). WorkManager for deferrable tasks (daily aggregation). Use both. |
| Date/Time | kotlinx-datetime 0.6.2 | java.time (desugaring) | java.time requires coreLibraryDesugaring. kotlinx-datetime is Kotlin-first, multiplatform-ready. |
| Onboarding | HorizontalPager (built-in) | AppIntro library | AppIntro is View-based, not Compose-native. HorizontalPager is the standard Compose approach. |
| Haptics | AndroidX built-in | Haptic Feedback library | No third-party library needed. Android's native APIs are comprehensive and cover all use cases. |

---

## What NOT to Use

| Avoid | Why | Use Instead |
|-------|-----|-------------|
| **Accompanist** | Deprecated. Permissions → official `rememberPermissionState`, SystemUiController → `enableEdgeToEdge`, Pager → `HorizontalPager`, Navigation Animation → built into `navigation-compose` 2.8+. | Official Compose APIs (already in your BOM) |
| **Vico v1.15.0** | Your current declared version is 2+ major versions behind. v3.0.0 had breaking changes but the migration is straightforward. v1.x bug support already ended. | Vico `3.0.3` |
| **Third-party onboarding libraries** (AppIntro, OnBoarding-compose) | View-based wrappers, not Compose-native. Add unnecessary dependencies. | `HorizontalPager` from Compose Foundation (already in your dependencies) |
| **VibrationEffect without version check** | `VibrationEffect.Composition` requires API 30. Your minSdk is 26. Must use version checks. | Use `if (Build.VERSION.SDK_INT >= 30)` for Composition, fall back to `createPrebaked()` on API 26-29 |
| **RxJava** | Reactive streams library. Your app uses StateFlow + coroutines (the modern standard). Adding RxJava would create two competing paradigms. | Continue with coroutines + StateFlow |
| **Realm / Room for simple key-value** | Overkill for tracking state. You already have DataStore. | DataStore for local state, Firestore for user data |
| **Jetpack Compose Compiler** plugin declaration | Already in your build. Don't add again. | Already configured via `kotlin-compose` plugin |

---

## Stack Patterns by Variant

### If Adding Analytics Charts
- Wire Vico 3.0.3 (already declared in catalog, just upgrade version + update imports)
- Use `CartesianChartHost` with `LineCartesianLayer` for screen time trends
- Use `ColumnCartesianLayer` for daily app usage breakdowns
- Use `rememberCartesianModelProducer` for reactive data binding to StateFlow

### If Adding Onboarding
- Use `HorizontalPager` + `PagerState` from Foundation
- Combine with `AnimatedContent` for page transitions
- Store completion flag in DataStore: `dataStore[ONBOARDING_COMPLETE] = true`
- No library needed — all built-in

### If Adding Haptic Feedback
- `LocalHapticFeedback.current.performHapticFeedback(HapticFeedbackType.LongPress)` for standard effects
- `VibrationEffect.createPrebaked(VibrationEffect.EFFECT_HEAVY_CLICK)` for stronger alerts
- `VibrationEffect.Composition` on API 30+ for custom patterns (e.g., "time's up" pulse pattern)
- Requires `VIBRATE` permission (already declared)

### If Adding AI Recommendations
- Continue using existing Gemini SDK for cloud-based personalization
- Consider Gemini Nano (on-device) for privacy-sensitive analysis — runs locally, no network needed
- Use WorkManager to periodically aggregate user data, then feed summary to Gemini for recommendations
- Pattern: `Worker` aggregates → `Firestore` stores summary → `ViewModel` fetches → Gemini generates advice

### If Adding DI (Hilt Migration)
- Start with `@HiltAndroidApp` on Application class
- Convert `ContextEngineService` and `OverlayService` to `@AndroidEntryPoint`
- Convert ViewModels to `@HiltViewModel` with `@Inject constructor`
- Move Firebase, DataStore, Gemini client creation to `@Module` providers
- Incremental migration — can coexist with manual DI during transition

---

## Version Compatibility

| Package | Compatible With | Notes |
|---------|----------------|-------|
| Vico 3.0.3 | Compose BOM 2025.07.00 | Uses Compose Multiplatform module, compatible with standard Compose |
| Vico 3.0.3 | Kotlin 2.0.21 | Requires Kotlin 1.9+, confirmed compatible |
| Lottie 6.7.1 | Compose BOM 2025.07.00 | `lottie-compose` depends on Compose stable APIs |
| Lottie 6.7.1 | minSdk 26 | Lottie supports minSdk 21+ |
| WorkManager 2.10.0 | Lifecycle 2.10.0 | Same major version family, designed to work together |
| Hilt 2.54 | AGP 9.0.1 | Hilt 2.54 supports AGP 8.x and 9.x |
| Hilt 2.54 | Kotlin 2.0.21 | Requires KSP or kapt. Recommend KSP for speed. |
| Hilt Navigation Compose 1.2.0 | Navigation Compose 2.8.0 | Compatible, both from AndroidX |
| kotlinx-datetime 0.6.2 | Kotlin 2.0.21 | Requires Kotlin 2.0+ |
| Firebase BOM 33.8.0 | All above | No conflicts with new additions |

---

## Sources

| Source | URL | Confidence |
|--------|-----|------------|
| Vico releases (v3.0.3 latest stable) | https://github.com/patrykandpatrick/vico/releases | HIGH — GitHub releases page |
| Vico v3.0.0 migration guide | https://guide.vico.patrykandpatrick.com/ | HIGH — official docs |
| Lottie Android releases (6.7.1) | https://github.com/airbnb/lottie-android/releases | HIGH — GitHub releases page |
| Android Haptics official guide | https://developer.android.com/develop/ui/views/haptics/haptic-feedback | HIGH — official Android docs |
| HorizontalPager docs | https://developer.android.com/develop/ui/compose/layouts/pager | HIGH — official Android docs |
| Accompanist deprecation | https://dev.to/myougatheaxo/accompanist-migration-guide-77o | MEDIUM — community article citing official deprecation |
| Hilt in 2026 patterns | https://medium.com/@ramadan123sayed/hilt-dependency-injection-in-2026 | MEDIUM — current community guide |
| WorkManager 2026 guide | https://medium.com/@syedovaiss/everything-you-need-to-know-about-android-workmanager-complete-guide | MEDIUM — current community guide |
| Gemini Nano on-device AI | https://developer.android.com/ai/gemini-nano | HIGH — official Android docs |

---

*Stack research for: MindfulFlow Android digital wellbeing app enhancement*
*Researched: 2026-03-29*
