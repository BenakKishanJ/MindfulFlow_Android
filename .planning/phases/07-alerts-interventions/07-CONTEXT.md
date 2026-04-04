# Phase 7: Alerts & Interventions - Context

**Gathered:** 2026-04-04
**Status:** Ready for planning

<domain>
## Phase Boundary

Phase 7 delivers the proactive intervention layer for posture monitoring. The detection engine (Phase 5) and calibration/UX (Phase 6) are complete. This phase adds:

1. **Sustained slouch alerts** — notification after configurable time in poor posture (default 10 min), respects quiet hours
2. **Haptic posture nudges** — distinct vibration pattern for posture correction via existing haptic system
3. **Posture-triggered exercise suggestions** — "20 min slouching → try neck stretch" linking to existing exercise library
4. **Weekly AI posture report** — WorkManager-triggered Gemini summary with push notification digest

This phase does NOT include: daily posture scoring, trend charts, or AI insights (Phase 8).

</domain>

<decisions>
## Implementation Decisions

### ALERT-01: Sustained Slouch Alerts
- Notification triggered after sustained poor posture exceeds configurable threshold (default 10 minutes)
- Must respect posture-specific quiet hours (separate from screen time quiet hours, already in DataStore)
- Notification should be distinct from screen time threshold alerts (different channel)
- Duration tracking must persist across 15s sampling windows (not reset each window)
- The PostureFusionEngine already has `consecutivePoorPostureDurationMs` getter (5s threshold for warning) — this needs to be extended to configurable 10min threshold

### ALERT-02: Haptic Posture Nudges
- Must use a DISTINCT vibration pattern from existing patterns (THRESHOLD_EXCEEDED, EYE_BREAK_REMINDER, DAILY_SUMMARY)
- Existing haptic system in OverlayService.kt `triggerHapticPattern()` handles all vibration patterns
- New AlertType enum value needed (e.g., POSTURE_NUDGE)
- Haptic should fire when alert is triggered, not continuously during poor posture
- Pattern should feel corrective/gentle, not alarming

### ALERT-03: Posture-Triggered Exercise Suggestions
- Map slouch duration to relevant exercises from existing ExerciseViewModel library
- Existing posture exercises: "Neck & Shoulder Release" (3min), "Upper Back Mobility" (5min)
- Suggestion should appear as a notification action or inline suggestion
- Link to existing ExercisesScreen via deep link or navigation
- Exercise mapping logic: short slouch → quick exercise, long slouch → longer exercise

### ALERT-04: Weekly AI Posture Report
- WorkManager periodic worker (weekly) triggers Gemini API call
- Must aggregate posture data from the week (not yet persisted — needs new data storage)
- Gemini prompt should include actual weekly posture statistics
- Push notification with digest summary
- Rate-limited: once per week only
- Graceful degradation when Gemini unavailable

### the agent's Discretion
- How to persist posture data for weekly aggregation (new DataStore vs existing WorkManager pattern)
- Exact notification channel name and priority for posture alerts
- Whether exercise suggestions appear in notification or as a separate UI element
- How to handle the sustained posture duration tracking across service sampling windows
- Weekly report trigger timing (which day/time)
- Whether to extend existing DailyAggregationWorker or create new PostureAggregationWorker

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Existing Posture Infrastructure
- `app/src/main/java/com/example/mindfulflow/InterventionManager.kt` — PostureStatus enum, InterventionState with postureStatus/eulerAngleX, updatePostureStatus()
- `app/src/main/java/com/example/mindfulflow/engine/PostureFusionEngine.kt` — FusedPostureReading, consecutivePoorPostureDurationMs, classifyPosture, isSustainedPoorPosture()
- `app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt` — 15s sampling windows, posture pipeline, existing threshold alert logic
- `app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt` — Posture DataStore keys, getPostureQuietHours(), posture thresholds

### Existing Haptic/Alert System
- `app/src/main/java/com/example/mindfulflow/InterventionManager.kt` — AlertType enum (NONE, THRESHOLD_EXCEEDED, EYE_BREAK_REMINDER, DAILY_SUMMARY), triggerAlert()
- `app/src/main/java/com/example/mindfulflow/services/OverlayService.kt` — triggerHapticPattern() with distinct patterns per AlertType

### Existing Exercise Library
- `app/src/main/java/com/example/mindfulflow/ui/screens/ExerciseViewModel.kt` — Exercise data model, posture exercises (p1, p2)
- `app/src/main/java/com/example/mindfulflow/ui/screens/ExercisesScreen.kt` — Exercise display, video player dialog

### Existing WorkManager Pattern
- `app/src/main/java/com/example/mindfulflow/services/DailyAggregationWorker.kt` — Existing periodic worker pattern for reference

### Navigation
- `app/src/main/java/com/example/mindfulflow/MainActivity.kt` — NavHost, screen routing

</canonical_refs>

<specifics>
## Specific Ideas

### Posture Quiet Hours
Already stored separately in DataStore: POSTURE_QUIET_HOURS_START_KEY (default 22), POSTURE_QUIET_HOURS_END_KEY (default 7). Use getPostureQuietHours() from AppCategoryRepository.

### Existing Haptic Patterns (OverlayService.kt)
- THRESHOLD_EXCEEDED: Two sharp buzzes [0, 200, 100, 200]
- EYE_BREAK_REMINDER: Gentle triple tap [0, 100, 50, 100, 50, 100]
- DAILY_SUMMARY: Single long buzz [0, 300]

### Posture Exercises in Library
- p1: "Neck & Shoulder Release" — 3 min
- p2: "Upper Back Mobility" — 5 min

### PostureFusionEngine Tracking
- `consecutivePoorPostureDurationMs` tracks continuous poor posture duration
- `isSustainedPoorPosture()` returns true after 5 seconds (current hardcoded threshold)
- This needs extension: configurable threshold (default 10 min = 600,000ms)

### DailyAggregationWorker Pattern
- Uses PeriodicWorkRequestBuilder with 15-minute minimum interval
- enqueueUniquePeriodicWork with REPLACE policy
- CoroutineWorker with doWork() suspend function

### AlertType enum
Currently: NONE, THRESHOLD_EXCEEDED, EYE_BREAK_REMINDER, DAILY_SUMMARY
Need to add: POSTURE_NUDGE, POSTURE_ALERT, WEEKLY_POSTURE_REPORT

</specifics>

<deferred>
## Deferred Ideas

- Daily posture score computation (Phase 8: ANAL-01)
- Posture trend charts (Phase 8: ANAL-02)
- AI posture insights on demand (Phase 8: ANAL-03)
- Posture section on Insights page (Phase 8: INT-03)

</deferred>

---

*Phase: 07-alerts-interventions*
*Context gathered: 2026-04-04 via GSD planner*
