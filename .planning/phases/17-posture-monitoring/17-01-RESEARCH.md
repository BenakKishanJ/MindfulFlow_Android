# Phase 17: Posture Monitoring - Research

**Researched:** 2026-04-10  
**Domain:** Posture detection and monitoring for digital wellbeing app  
**Confidence:** HIGH

## Summary

The codebase has extensive posture infrastructure already implemented (detection, fusion engine, alerts, settings). The gap is in **displaying real-time posture data on PostureScreen** — the UI shows hardcoded placeholder values instead of live data from InterventionManager. No historical posture data is persisted to Firestore, and there's no PostureHistoryViewModel to manage chart data.

**Primary recommendation:** Wire PostureScreen to live InterventionManager data + add historical posture storage to Firestore for charts.

## What's Already Implemented

### Detection Layer (COMPLETE)
| Component | File | Status |
|-----------|------|--------|
| PostureDetector | `detection/PostureDetector.kt` | ✅ Complete - extracts Euler angles from ML Kit |
| MergedCameraAnalyzer | `detection/MergedCameraAnalyzer.kt` | ✅ Complete - combined face/mesh analysis |
| PostureFusionEngine | `engine/PostureFusionEngine.kt` | ✅ Complete - sensor fusion, IPD, temporal smoothing |
| ImuTiltSensor | `sensors/ImuTiltSensor.kt` | ✅ Complete - IMU tilt detection |

### Data Layer (COMPLETE)
| Component | File | Status |
|-----------|------|--------|
| AppCategoryRepository | `repository/AppCategoryRepository.kt` | ✅ Complete - all posture DataStore prefs |
| PostureStatus enum | `InterventionManager.kt` | ✅ GOOD, FAIR, POOR, UNKNOWN |

### Services (COMPLETE)
| Component | File | Status |
|-----------|------|--------|
| ContextEngineService | `services/ContextEngineService.kt` | ✅ Complete - posture sampling, alerts, exercise suggestions |
| WeeklyPostureReportWorker | `services/WeeklyPostureReportWorker.kt` | ✅ Complete - weekly AI reports |

### UI Layer (PARTIAL)
| Component | File | Status |
|-----------|------|--------|
| PostureScreen | `ui/screens/PostureScreen.kt` | ⚠️ UI complete, data is PLACEHOLDER |
| PostureViewModel | `ui/screens/PostureViewModel.kt` | ✅ Settings/calibration, NOT connected to PostureScreen |
| PostureSettingsScreen | `ui/screens/PostureSettingsScreen.kt` | ✅ Complete - thresholds, quiet hours |
| PostureStatusIndicator | `ui/components/PostureStatusIndicator.kt` | ✅ Complete |

### Navigation (COMPLETE)
| Component | File | Status |
|-----------|------|--------|
| Screen.kt | `navigation/Screen.kt` | ✅ Posture route defined |
| MainActivity.kt | `MainActivity.kt` | ✅ PostureScreen wired |

## Standard Stack

### Core (Already Wired)
| Library | Version | Purpose |
|---------|---------|---------|
| Google ML Kit Face Detection | 16.0.0-beta2 | Euler angle extraction |
| Google ML Kit Face Mesh | 16.0.0-beta2 | EAR-based blink detection |
| Android Sensor Framework | built-in | Rotation Vector for IMU fusion |
| DataStore Preferences | 1.1.1 | Local posture settings storage |

### Missing for Full Feature
| Library | Version | Purpose | Status |
|---------|---------|---------|--------|
| Firebase Firestore | (via platform) | Posture history storage | **NOT YET USED** |
| Vico (charts) | 1.15.0 (defined in libs) | Trend charts | **NOT YET WIRED** |

## Architecture Patterns

### Current Data Flow
```
ContextEngineService (15s sampling)
    ↓
    PostureFusionEngine.fusedPosture (StateFlow)
    ↓
    InterventionManager.updatePostureStatus()
    ↓
    ❌ PostureScreen shows HARDCODED values
```

### Target Data Flow
```
ContextEngineService (15s sampling)
    ↓
    PostureFusionEngine.fusedPosture (StateFlow)
    ↓
    InterventionManager.updatePostureStatus()
    ↓
    PostureScreen (observes InterventionManager.state)
    ↓
    Firestore: save posture snapshots hourly
    ↓
    PostureScreen.chart loads history from Firestore
```

### Pattern: Dual Observation
- **Real-time:** PostureScreen observes `InterventionManager.state` for live posture status
- **Historical:** Separately load posture history from Firestore for charts

## What Needs to be Built

### Task 17-01: Wire Live Posture Data to UI
**Files to modify:**
- `ui/screens/PostureScreen.kt` — Replace hardcoded values with `InterventionManager.state.collectAsState()`

**Changes:**
```kotlin
// Replace lines 69-74 with:
val interventionState by InterventionManager.state.collectAsState()
val postureStatus = interventionState.postureStatus
val postureScore = calculateScore(postureStatus) // 100 = GOOD, 60 = FAIR, 30 = POOR
val currentAngle = interventionState.eulerAngleX
```

### Task 17-02: Implement Posture History Storage
**Files to create:**
- `repository/PostureHistoryRepository.kt`

**Firestore schema:**
```
users/{userId}/posture/{timestamp}
├── score (int, 0-100)
├── status (string: "GOOD"|"FAIR"|"POOR")
├── angle (float, degrees from baseline)
├── slouchDuration (int, seconds)
└── timestamp (server timestamp)
```

**Save strategy:** Hourly snapshots from ContextEngineService

### Task 17-03: Load Posture History for Charts
**Files to modify:**
- `ui/screens/PostureScreen.kt` — Load 7-day history from Firestore
- Use existing `BentoLineChart` with Vico (already in libs.versions.toml)

**Query:** Last 7 days, grouped by day, averaged score

### Task 17-04: Posture Exercise Deep Links
**Files to modify:**
- `ui/screens/PostureScreen.kt` — Exercise cards navigate to ExercisesScreen
- `MainActivity.kt` — Add route for posture exercises sub-screen

### Task 17-05: Posture Settings Navigation
**Files to modify:**
- `ui/screens/PostureScreen.kt` — Settings card navigates to `PostureSettingsScreen`
- Add navigation in `MainActivity.kt` NavHost

## Don't Hand-Roll

| Problem | Existing Solution |
|---------|------------------|
| Posture detection | ✅ PostureFusionEngine with IMU fusion |
| Alert logic | ✅ ContextEngineService with quiet hours |
| Chart rendering | ✅ BentoLineChart + Vico already in deps |
| Historical data | ❌ NOT YET — needs Firestore |

## Common Pitfalls

### Pitfall 1: Stale Posture Data on Screen
**What goes wrong:** PostureScreen shows last reading from hours ago
**Why it happens:** No continuous observation of InterventionManager
**How to avoid:** Collect InterventionManager.state as StateFlow in PostureScreen

### Pitfall 2: Chart Shows Empty on First Load
**What goes wrong:** No historical data in Firestore yet
**Why it happens:** Only saving starts after phase implementation
**How to avoid:** Show empty state with "Data collection starts after first session"

### Pitfall 3: Performance Issues from Firestore Reads
**What goes wrong:** Loading 7-day history on every screen open is slow
**Why it happens:** N+1 queries, no caching
**How to avoid:** Cache locally in DataStore, sync hourly from service

## Code Examples

### Observing Live Posture in PostureScreen
```kotlin
// Source: InterventionManager pattern (existing in PostureSettingsScreen)
val postureState by InterventionManager.state.collectAsState()

// Convert status to score
fun calculateScore(status: PostureStatus): Int = when (status) {
    PostureStatus.GOOD -> 100
    PostureStatus.FAIR -> 60
    PostureStatus.POOR -> 30
    PostureStatus.UNKNOWN -> 0
}
```

### Firestore Posture Snapshot (to implement)
```kotlin
// Source: Existing pattern from ProfileViewModel
val postureData = mapOf(
    "score" to score,
    "status" to status.name,
    "angle" to angle,
    "slouchDuration" to slouchSeconds,
    "timestamp" to FieldValue.serverTimestamp()
)
db.collection("users").document(uid).collection("posture")
    .document(timestamp.toString()).set(postureData)
```

## Environment Availability

| Dependency | Required By | Available | Version |
|------------|------------|-----------|----------|
| CameraX | Posture detection | ✅ | 1.4.0 |
| ML Kit Face Detection | Posture angles | ✅ | 16.0.0-beta2 |
| ML Kit Face Mesh | Blink analysis | ✅ | 16.0.0-beta2 |
| Rotation Vector | IMU tilt | ✅ | built-in |
| Firebase Firestore | History storage | ✅ | 33.8.0 (BOM) |

No external dependencies missing.

## Validation Architecture

Skip — this is a data wiring + storage phase, not a test-heavy feature. Existing test patterns apply after posture data flows are established.

## Sources

### Primary (HIGH confidence)
- `InterventionManager.kt` - Current posture state source
- `ContextEngineService.kt` - Where posture analysis runs
- `AppCategoryRepository.kt` - Local settings storage

### Secondary (MEDIUM confidence)
- PostureScreen.kt - Current placeholder patterns
- PostureSettingsScreen.kt - Real-time display pattern to replicate

## Research Complete

**Phase:** 17 - Posture Monitoring  
**Confidence:** HIGH

### Key Findings
- Posture detection infrastructure is COMPLETE (fusion engine, IMU, ML Kit)
- PostureScreen UI exists but shows hardcoded PLACEHOLDER values
- Missing: live data wiring to PostureScreen + Firestore history storage
- Alert/calibration/settings UI is fully functional

### File Created
`.planning/phases/17-posture-monitoring/17-01-RESEARCH.md`

### Ready for Planning
Research complete. Proceed to 17-01-PLAN.md for live data wiring tasks.