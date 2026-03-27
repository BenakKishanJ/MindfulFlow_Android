# External Integrations

**Analysis Date:** 2026-03-27

## APIs & External Services

**Google Gemini (AI Chatbot):**
- Service: Google Generative AI — Gemini 2.5 Flash model
- SDK: `com.google.ai.client.generativeai:generativeai:0.9.0`
- Usage: AI wellness coach chatbot — user sends text prompts, model returns conversational responses with markdown
- Implementation: `app/src/main/java/com/example/mindfulflow/ui/screens/ChatViewModel.kt`
- Auth: API key from `BuildConfig.GEMINI_API_KEY` (sourced from `local.properties` via `GEMINI_API_KEY`)
- Model name: `"gemini-2.5-flash"`

**Google ML Kit (Blink Detection):**
- Service: ML Kit Face Mesh Detection
- SDK: `com.google.mlkit:face-mesh-detection:16.0.0-beta2`
- Usage: Real-time eye aspect ratio (EAR) calculation to detect blinks via front camera; determines ocular health status (STRAINED vs HEALTHY)
- Implementation: `app/src/main/java/com/example/mindfulflow/ui/screens/BlinkAnalyzer.kt`
- Integration: Used in `ContextEngineService` (`app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt`) for periodic 15-second blink sampling

## Data Storage

**Firebase Firestore (Cloud Database):**
- Provider: Google Firebase
- SDK: `com.google.firebase:firebase-firestore-ktx` (via BOM 33.8.0)
- Config: `app/google-services.json`
- Usage:
  - User profile storage (`users/{uid}`) — username, email, birth year, gender
  - App category classification (`users/{uid}/app_categories/{packageName}`) — distraction/productivity/utility labels
- Implementation:
  - `app/src/main/java/com/example/mindfulflow/ui/screens/AuthViewModel.kt` (user profiles)
  - `app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt` (app categories, Firestore sync)

**Local Storage — DataStore Preferences:**
- SDK: `androidx.datastore:datastore-preferences:1.1.1`
- Usage: Local cache for app categories and tracking preferences; serves as fast offline-first layer synced with Firestore
- Implementation: `app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt`
- Key stored data:
  - `tracking_enabled` (Boolean)
  - `distraction_time_minutes` (Long)
  - Per-package category mappings (String keys)

**No relational database (Room not used).**

## Authentication & Identity

**Firebase Authentication:**
- Provider: Google Firebase Auth
- SDK: `com.google.firebase:firebase-auth-ktx` (via BOM 33.8.0)
- Method: Email/password only (no social login, no anonymous auth)
- Implementation: `app/src/main/java/com/example/mindfulflow/ui/screens/AuthViewModel.kt`
- Features:
  - `signInWithEmailAndPassword` — login
  - `createUserWithEmailAndPassword` — registration with profile creation
  - `signOut` — logout
- State: Managed via `AuthState` sealed class (`Unauthenticated`, `Loading`, `Authenticated`, `Error`)

## Computer Vision / Camera

**CameraX:**
- SDK: `androidx.camera:camera-*:1.4.0`
- Usage: Front camera access for periodic blink sampling in `ContextEngineService`
- Implementation: `app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt`
- Strategy: `STRATEGY_KEEP_ONLY_LATEST` backpressure; 15-second analysis windows bound to `LifecycleService`

## Media Playback

**Media3 ExoPlayer:**
- SDK: `androidx.media3:media3-exoplayer:1.3.0`, `media3-ui:1.3.0`, `media3-common:1.3.0`
- Usage: Exercise video playback on the Exercises screen
- Files: `app/src/main/java/com/example/mindfulflow/ui/screens/ExercisesScreen.kt`, `ExerciseViewModel.kt`

## Background Services

**Foreground Services (custom):**
- `OverlayService` (`app/src/main/java/com/example/mindfulflow/services/OverlayService.kt`)
  - Type: `dataSync`
  - Purpose: Floating bubble overlay shown when app is backgrounded
- `ContextEngineService` (`app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt`)
  - Type: `camera|dataSync`
  - Purpose: Monitors foreground app usage, tracks distraction time, triggers periodic blink analysis
  - Uses `UsageStatsManager` for app detection, `ProcessCameraProvider` for camera, `WakeLock` for persistence

## Usage Monitoring

**Android UsageStatsManager:**
- System API (no external SDK)
- Permission: `PACKAGE_USAGE_STATS`
- Usage: Detects currently foreground app every 5 seconds to classify as DISTRACTION / PRODUCTIVITY / UTILITY
- Implementation: `app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt`

## Monitoring & Observability

**Error Tracking:** None (no Crashlytics, Sentry, or similar)

**Logging:** Android `Log.*` — no centralized logging service

**Analytics:** None (no Firebase Analytics, no Mixpanel, etc.)

## CI/CD & Deployment

**CI Pipeline:** Not detected

**Hosting:** Local Android build only (no Firebase App Distribution, no Play Store automation detected)

## Environment Configuration

**Required files:**
- `local.properties` — Contains `GEMINI_API_KEY` (read at build time, injected into `BuildConfig`)
- `app/google-services.json` — Firebase project configuration (project ID, API keys, OAuth clients)

**Secrets management:**
- Gemini API key: `local.properties` (gitignored, build-time injection)
- Firebase keys: `app/google-services.json` (contains Firebase API keys; committed to repo — see CONCERNS.md)

## Webhooks & Callbacks

**Incoming:** None detected

**Outgoing:** None detected (no webhook endpoints, no push notification sender)

---

*Integration audit: 2026-03-27*
