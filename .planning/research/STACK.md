# Technology Stack: Posture Monitoring

**Project:** MindfulFlow - Posture Monitoring Feature
**Researched:** 2026-04-03

## Executive Summary

Posture detection for MindfulFlow requires two complementary signals: (1) head orientation from ML Kit Face Detection Euler angles (camera-based), and (2) device tilt from the Android Rotation Vector sensor (IMU-based). These are fused to distinguish "head tilting down to look at phone" (posture risk) from "phone being held at a normal angle." The existing CameraX + ML Kit Face Mesh pipeline provides the camera infrastructure; the existing foreground service pattern provides the sampling architecture. Only one new dependency is required.

---

## 1. New Dependencies

### ML Kit Face Detection (separate from existing Face Mesh)

| Library | Version | Purpose | Why |
|---------|---------|---------|-----|
| `com.google.mlkit:face-detection` | **16.1.7** (bundled) | Head Euler angles (X, Y, Z) for face orientation | Face Mesh Detection (already in project) does NOT provide Euler angles. Only the Face Detection API exposes `headEulerAngleX`, `headEulerAngleY`, `headEulerAngleZ`. These are the primary signal for head tilt/posture from the camera. |
| **OR** `com.google.android.gms:play-services-mlkit-face-detection` | **17.1.0** (unbundled) | Same as above, but model downloaded via Play Services | +800KB app size vs +6.9MB bundled. Requires minSdk 23 (we are at 26, so fine). Risk: user may have to wait for model download before first use. |

**Recommendation: Use the bundled version (16.1.7).** MindfulFlow already ships a bundled ML model (Face Mesh at 16.0.0-beta2). Adding another ~6.9MB is acceptable for a digital wellbeing app where offline-first, immediate availability matters. The unbundled version introduces a cold-start failure mode - if the model has not downloaded, posture detection silently produces no results.

### CameraX ML Kit Vision Bridge (optional but recommended)

| Library | Version | Purpose | Why |
|---------|---------|---------|-----|
| `androidx.camera:camera-mlkit-vision` | **1.4.0** (match existing CameraX) | `MlKitAnalyzer` - runs ML Kit detectors on CameraX frames with automatic lifecycle management | Currently, `BlinkAnalyzer` and `ContextEngineService` manually create `InputImage` from `ImageProxy` and call `detector.process()`. `MlKitAnalyzer` handles this plumbing, supports running multiple detectors on the same camera stream, and manages executor lifecycle. Not strictly required but eliminates boilerplate and reduces camera freeze risk. |

**Recommendation: Add this.** It enables running Face Detection and Face Mesh on the same camera stream simultaneously without manual `ImageProxy` management. This is critical because the existing blink detection uses Face Mesh - you want both running on one camera session.

### No Additional IMU Sensor Libraries Needed

`Sensor.TYPE_ROTATION_VECTOR` is part of the Android framework (`android.hardware.Sensor`). **No external dependency required.** It is available on all Android devices since API 9 and uses the device's built-in sensor fusion (accelerometer + gyroscope + magnetometer) managed by the OS.

---

## 2. Existing Dependencies (Reuse Opportunities)

| Existing Dependency | How Posture Reuses It |
|---------------------|----------------------|
| **CameraX 1.4.0** (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`) | Same camera pipeline. The front camera `ImageAnalysis` use case already exists in `ContextEngineService.analyzeBlinks()`. Posture detection plugs into the same `ImageAnalysis` stream - either as a second analyzer or merged into a single analyzer. |
| **ML Kit Face Mesh 16.0.0-beta2** | Keep for blink detection. Face Mesh and Face Detection are separate APIs - both can run on the same camera stream. Do NOT replace Face Mesh with Face Detection; Face Mesh gives you the 468-point mesh needed for EAR (blink) calculation, while Face Detection gives you Euler angles. They complement each other. |
| **InterventionManager** (singleton object) | Already has `updateOcularStatus()` pattern. Add `updatePostureStatus()` following the same pattern. Already exposes `StateFlow<InterventionState>` - add posture fields to `InterventionState`. |
| **DataStore Preferences** | Store posture thresholds, toggle state, and aggregated daily posture scores locally. Same pattern as `AppCategoryRepository` for app categories. |
| **Firebase Firestore** | Sync posture history for cross-device analytics and Gemini coaching context. Same pattern as user profile sync. |
| **Vico 3.0.3** | Already wired for trend visualization. Add posture timeline charts (head tilt over time, posture score trends). |
| **WorkManager 2.9.1** | Already used for daily aggregation. Add a `PostureAggregationWorker` that rolls up raw posture samples into daily/hourly summaries. |
| **Gemini 2.5 Flash** | Already integrated. Feed posture data into coaching prompts ("You tend to tilt your head down 15 degrees more during evening scrolling sessions"). |
| **LifecycleService** (`ContextEngineService`) | Extend the existing foreground service to include posture sampling alongside blink sampling. No new service needed. |
| **Material 3 + Jetpack Compose** | Posture settings screen, posture history screen, posture alert dialogs - all follow existing screen patterns. |

---

## 3. Integration Points

### 3.1 Camera Pipeline - Merged Analyzer

**Current state:** `ContextEngineService.analyzeBlinks()` creates a temporary CameraX session, binds `BlinkAnalyzer` (Face Mesh), runs for 15 seconds, unbinds.

**Posture integration:** Create a `PostureAnalyzer` that runs ML Kit Face Detection on the same camera stream. Two approaches:

**Approach A - Single merged analyzer (recommended):**

```
CameraX ImageAnalysis -> PostureAndBlinkAnalyzer
  +-- ML Kit Face Detection -> headEulerAngleX/Y/Z
  +-- ML Kit Face Mesh -> EAR blink calculation
```

Use `MlKitAnalyzer` from `camera-mlkit-vision` to run both detectors on one stream:

```kotlin
val analyzers = mapOf(
    faceDetector to faceDetectionExecutor,
    faceMeshDetector to faceMeshExecutor
)
val mlKitAnalyzer = MlKitAnalyzer(analyzers, CameraXConfig.EXECUTOR, coroutineScope) { results ->
    val faces = results.getValue(faceDetector)
    val meshes = results.getValue(faceMeshDetector)
    // Process both
}
```

**Approach B - Sequential sampling (simpler, less efficient):**

Keep the existing pattern but alternate between blink sampling and posture sampling on different intervals. Lower battery impact but less correlated data.

### 3.2 Euler Angle to Posture Score Mapping

ML Kit Face Detection provides three Euler angles:

- **Euler X**: Head tilted up/down (positive = looking up). **Primary posture signal.** Negative values indicate "head down" (text neck).
- **Euler Y**: Head turned left/right (positive = looking right). Secondary signal for asymmetric posture.
- **Euler Z**: Head tilted sideways (positive = counter-clockwise roll). Secondary signal for neck strain.

**Critical: Euler angles are only available when NOT using `LANDMARK_MODE_NONE` + `CONTOUR_MODE_ALL` + `CLASSIFICATION_MODE_NONE` + `PERFORMANCE_MODE_FAST` together.** The docs explicitly state: "ML Kit doesn't report the Euler X, Y or Z angle when LANDMARK_MODE_NONE, CONTOUR_MODE_ALL, CLASSIFICATION_MODE_NONE and PERFORMANCE_MODE_FAST are set together."

**Required configuration for Euler angles:**

```kotlin
val postureDetectorOptions = FaceDetectorOptions.Builder()
    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
    .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)  // Required for Euler angles
    .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
    .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
    .build()
```

### 3.3 IMU Sensor Fusion - TYPE_ROTATION_VECTOR

**Use `Sensor.TYPE_ROTATION_VECTOR` directly.** No custom Kalman filter or complementary filter needed - Android's Rotation Vector sensor already performs sensor fusion internally (accelerometer + gyroscope + magnetometer via the OS).

```kotlin
val sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
val rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
sensorManager.registerListener(
    postureSensorListener,
    rotationVectorSensor,
    SensorManager.SENSOR_DELAY_NORMAL  // ~5Hz - sufficient for posture
)
```

**Why `SENSOR_DELAY_NORMAL` and not `SENSOR_DELAY_GAME`:** Posture changes happen over seconds, not milliseconds. `NORMAL` (~5Hz) is sufficient and dramatically reduces battery drain vs `GAME` (~50Hz) or `FASTEST`.

**What the Rotation Vector gives you:** A unit quaternion representing device orientation relative to Earth's coordinate frame. Convert to Euler angles (pitch, roll, yaw) using `SensorManager.getOrientation()`:

```kotlin
val rotationMatrix = FloatArray(9)
val orientationAngles = FloatArray(3)
SensorManager.getRotationMatrixFromVector(rotationMatrix, sensorEvent.values)
SensorManager.getOrientation(rotationMatrix, orientationAngles)
// orientationAngles[0] = azimuth (yaw)
// orientationAngles[1] = pitch (device tilt forward/back)
// orientationAngles[2] = roll (device tilt left/right)
```

### 3.4 Sensor Fusion Strategy: Camera Euler + IMU Rotation Vector

**Do NOT implement a custom Kalman filter.** The two data sources serve different purposes:

| Signal | What It Measures | Strengths | Weaknesses |
|--------|-----------------|-----------|------------|
| ML Kit Euler X | Head angle relative to camera | Directly measures head posture | Requires camera active, front-facing, face visible |
| IMU Pitch | Device tilt angle relative to gravity | Always available, low battery | Measures device, not head (correlated but not identical) |

**Fusion approach - weighted correlation (simple, effective):**

1. When camera is active and face is detected: **trust ML Kit Euler X as primary** (measures actual head position)
2. When camera is inactive or no face detected: **fall back to IMU pitch** (device tilt as proxy)
3. Use IMU to validate camera readings: if Euler X says "head down 30 degrees" but IMU says "device is flat on table," the reading is likely spurious

This avoids the complexity of a Kalman filter while being more robust than either signal alone.

### 3.5 Data Flow

```
ContextEngineService (foreground)
  +-- PostureAnalyzer (CameraX -> ML Kit Face Detection)
  |     +-- headEulerAngleX -> PostureSample
  +-- PostureSensorListener (SensorManager -> TYPE_ROTATION_VECTOR)
  |     +-- device pitch -> PostureSample
  +-- PostureAggregator (combines + scores)
  |     +-- PostureScore (0-100) -> InterventionManager
  +-- WorkManager (PostureAggregationWorker)
        +-- Daily summary -> Firestore + DataStore

InterventionManager
  +-- updatePostureStatus(status: PostureStatus, score: Int)
        +-- StateFlow -> UI (PostureScreen, MindfulBubble)
```

### 3.6 InterventionManager Extension

Add to existing `InterventionState`:

```kotlin
data class InterventionState(
    // ... existing fields ...
    val postureStatus: PostureStatus = PostureStatus.UNKNOWN,
    val postureScore: Int = 100,  // 0 = worst, 100 = perfect
    val headTiltAngle: Float = 0f  // degrees, negative = head down
)

enum class PostureStatus {
    GOOD,      // Head tilt < 15 degrees down
    FAIR,      // Head tilt 15-30 degrees down
    POOR,      // Head tilt > 30 degrees down
    UNKNOWN
}
```

---

## 4. What NOT to Add (and Why)

### DO NOT Add ML Kit Pose Detection

**Library:** `com.google.mlkit:pose-detection`
**Why not:** ML Kit Pose Detection detects **body pose** (shoulders, elbows, hips, knees) - it is designed for full-body exercise tracking, not head/neck posture from a front-facing phone camera. It requires the user's torso to be visible in frame, which is unrealistic for phone-held usage. It also adds ~10MB bundled model. The Euler angles from Face Detection are the correct signal for "text neck" / head-forward posture.

### DO NOT Add Custom Sensor Fusion Libraries

**Libraries:** Any third-party Kalman filter, complementary filter, or sensor fusion library
**Why not:** Android's `TYPE_ROTATION_VECTOR` already performs hardware-level sensor fusion. For posture detection at ~5Hz sampling, a simple weighted average or threshold-based approach is sufficient. Adding a Kalman filter library introduces dependency bloat for marginal accuracy gains on a use case where the noise floor is dominated by user behavior (moving the phone), not sensor noise.

### DO NOT Add Sensor.TYPE_ORIENTATION

**Why not:** Deprecated since API 8. It is a synthetic sensor that combines accelerometer and magnetometer data - less accurate than `TYPE_ROTATION_VECTOR` which also includes gyroscope data. Any tutorial still recommending `TYPE_ORIENTATION` is outdated.

### DO NOT Add a Separate Foreground Service for Posture

**Why not:** `ContextEngineService` already runs as a foreground service with `camera|dataSync` foreground type. It already manages the CameraX lifecycle. Adding posture detection to the existing service avoids:
- Duplicate camera access conflicts
- Multiple foreground notifications (user-facing annoyance)
- Additional battery overhead from service lifecycle management

### DO NOT Add Room Database for Posture Data

**Why not:** The project already uses DataStore Preferences for local state and Firestore for cloud sync. Posture data follows the same pattern:
- Real-time state -> `InterventionManager` (in-memory StateFlow)
- Aggregated daily summaries -> DataStore (local) + Firestore (cloud)
- Raw samples -> Not persisted (too high volume, only aggregated data matters)

Adding Room introduces migration complexity, DAO boilerplate, and a persistence layer the project does not otherwise need.

### DO NOT Add camera-mlkit-vision If Using Sequential Sampling

**Why not:** If you choose Approach B (sequential sampling - alternating between blink and posture analysis on separate camera sessions), the `MlKitAnalyzer` bridge adds no value. It only helps when running multiple detectors on the same stream simultaneously. Do not add it unless you are merging the analyzers.

### DO NOT Replace Face Mesh with Face Detection

**Why not:** Face Mesh gives you 468 landmark points needed for EAR (Eye Aspect Ratio) blink calculation. Face Detection gives you Euler angles but only a bounding box + optional contours. They are complementary, not interchangeable. Keep both.

---

## 5. Technical Considerations for Android Sensor Fusion

### 5.1 minSdk Compatibility

- ML Kit Face Detection requires **minSdk 23**. MindfulFlow is at **minSdk 26**. No conflict.
- `Sensor.TYPE_ROTATION_VECTOR` available since API 9. No conflict.
- `MlKitAnalyzer` (camera-mlkit-vision) requires CameraX 1.1.0+. We are at 1.4.0. No conflict.

### 5.2 Battery Impact

| Component | Estimated Impact | Mitigation |
|-----------|-----------------|------------|
| ML Kit Face Detection (FAST mode) | Moderate (~5-10% CPU during active sampling) | Sample at intervals (like existing 15-second blink windows), not continuous |
| TYPE_ROTATION_VECTOR at NORMAL delay | Low (~1-2% CPU) | Register/unregister with camera session lifecycle |
| Combined (both active) | Moderate (~7-12% CPU during sampling windows) | Same 15-second sampling window as blink detection |

**Key insight:** The existing `analyzeBlinks()` pattern samples for 15 seconds then releases the camera. Posture detection should follow the same pattern - sample during the same 15-second window, collect both blink and posture data, then release everything.

### 5.3 Permission Implications

- **CAMERA permission:** Already declared and used. No change needed.
- **No new permissions needed** for `TYPE_ROTATION_VECTOR` - it is a standard sensor that requires no runtime permission.
- **Foreground service type:** The existing `ContextEngineService` declares `camera|dataSync`. This covers both camera-based posture detection and sensor data collection.

### 5.4 Portrait Mode Euler Angle Quirk

**Known issue:** ML Kit Euler angles are reported relative to the camera sensor's native orientation (landscape). In portrait mode (how users hold phones), Euler X and Y values need coordinate transformation.

The existing `BlinkAnalyzer` already handles rotation via `imageProxy.imageInfo.rotationDegrees`. For Euler angles:
- **Euler X in portrait:** Maps to actual head tilt up/down (this is what you want for posture)
- **Euler Y in portrait:** Maps to head turn left/right
- The values are already compensated by ML Kit based on the image rotation - no manual transformation needed when using `InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)`

However, there is a [known community-reported issue](https://github.com/flutter-ml/google_ml_kit_flutter/issues/530) where Euler X/Y can appear inverted in portrait mode on some devices. **Mitigation:** Calibrate with a baseline reading when the user first enables posture detection ("hold your phone at your normal viewing angle for 5 seconds").

### 5.5 Camera Contention

**Problem:** `ContextEngineService` already binds/unbinds the camera for blink sampling. If the user opens the app and the blink analysis is running, there will be a camera conflict.

**Mitigation:** The existing code already handles this with try/catch in `analyzeBlinks()`. Extend the same pattern - if camera is busy, skip the posture sample and try again on the next interval.

### 5.6 Data Aggregation Strategy

Raw posture samples (~one every 200ms during 15-second windows) should NOT be persisted individually. Instead:

1. **During sampling window:** Collect all Euler X readings, compute mean and standard deviation
2. **At window end:** Create a `PostureSample` with `{ avgTilt, maxTilt, timeInPoorPosture, timestamp }`
3. **Hourly aggregation (WorkManager):** Roll up samples into hourly summaries
4. **Daily aggregation (WorkManager):** Produce daily posture score (0-100)

This mirrors the existing blink detection pattern (count blinks in 15s -> compute BPM).

### 5.7 App Size Impact

| Addition | Size Impact |
|----------|-------------|
| `face-detection:16.1.7` (bundled) | +6.9 MB |
| `camera-mlkit-vision:1.4.0` | ~200 KB |
| Posture detection code (new classes) | ~50 KB |
| **Total** | **~7.1 MB** |

Existing APK already includes Face Mesh (~8MB bundled) + Gemini SDK + Firebase. The incremental impact is ~30% on the ML model footprint but acceptable for a feature that differentiates the app.

---

## Summary: Dependency Changes

### Add to `libs.versions.toml`:

```toml
[versions]
mlkitFaceDetection = "16.1.7"
cameraMlkitVision = "1.4.0"

[libraries]
google-mlkit-face-detection = { group = "com.google.mlkit", name = "face-detection", version.ref = "mlkitFaceDetection" }
androidx-camera-mlkit-vision = { group = "androidx.camera", name = "camera-mlkit-vision", version.ref = "cameraMlkitVision" }
```

### Add to `app/build.gradle.kts`:

```kotlin
// --- Posture Detection ---
implementation(libs.google.mlkit.face.detection)
implementation(libs.androidx.camera.mlkit.vision)  // Only if using MlKitAnalyzer approach
```

### No changes needed for:

- Sensor API (built into Android framework)
- Permissions (CAMERA already declared)
- Foreground service types (camera|dataSync already declared)
- DataStore, Firestore, WorkManager, Vico, Gemini (all already present)

## Sources

- [ML Kit Face Detection Android - Official Docs](https://developers.google.com/ml-kit/vision/face-detection/android) - **HIGH confidence** (official, verified 2026-04-02)
- [ML Kit Face Detection Concepts - Euler Angles](https://developers.google.com/ml-kit/vision/face-detection/face-detection-concepts) - **HIGH confidence** (official, verified 2026-04-02)
- [ML Kit Face Detection API Reference](https://developers.google.com/android/reference/com/google/mlkit/vision/face/Face) - **HIGH confidence** (official)
- [CameraX MlKitAnalyzer - Official Docs](https://developer.android.com/media/camera/camerax/mlkitanalyzer) - **HIGH confidence** (official)
- [CameraX MlKitAnalyzer API Reference](https://developer.android.com/reference/kotlin/androidx/camera/mlkit/vision/MlKitAnalyzer) - **HIGH confidence** (official)
- [Known issue: Euler angles in portrait mode](https://github.com/flutter-ml/google_ml_kit_flutter/issues/530) - **MEDIUM confidence** (community-reported, Flutter wrapper but same underlying ML Kit behavior)
- [Android Sensor.TYPE_ROTATION_VECTOR](https://developer.android.com/reference/android/hardware/Sensor#TYPE_ROTATION_VECTOR) - **HIGH confidence** (official Android docs)
- [Comparison: TYPE_ROTATION_VECTOR vs Complementary Filter](https://stackoverflow.com/questions/30573588) - **MEDIUM confidence** (community consensus, older but still valid)
