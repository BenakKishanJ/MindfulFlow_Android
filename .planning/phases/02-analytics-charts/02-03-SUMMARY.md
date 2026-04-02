---
phase: 02-analytics-charts
plan: 03
subsystem: analytics
tags: [insights, comparison, confidence, badges, eyetracking]
dependency_graph:
  requires: [02-01, 02-02]
  provides: [comparison-logic, confidence-badge, insight-cards]
  affects: [InsightsScreen, AnalyticsViewModel]
tech_stack:
  added:
    - ComparisonResult data class for today vs average comparison
    - EyeConfidence enum (HIGH, LOW, TRACKING)
    - InsightCard and ConfidenceBadge composables
  patterns:
    - Computed val properties derived from StateFlow
    - Pill-shaped Surface badges with color-coded backgrounds
    - Color-coded comparison arrows (SageGreen / warm orange-red)
key_files:
  created: []
  modified:
    - app/src/main/java/com/example/mindfulflow/ui/screens/AnalyticsViewModel.kt
    - app/src/main/java/com/example/mindfulflow/ui/screens/InsightsScreen.kt
decisions:
  - ComparisonResult uses computed val (not StateFlow) since derived from dailyAggregates
  - Confidence thresholds: HIGH > 100 samples, LOW > 20, TRACKING <= 20
  - Warm orange-red (#D4785C) used for regression instead of harsh red
  - Blink rate value hidden when confidence is TRACKING, shows "Collecting data..."
  - ConfidenceBadge appears in both insights section and camera card header
metrics:
  duration: ~5min
  completed: 2026-04-02
---

# Phase 02 Plan 03: Comparative Insights & Eye Health Confidence Summary

**One-liner:** Comparison cards showing today vs 7-day average with directional arrows and color coding, plus eye health confidence badges that gate low-confidence blink data.

## What Was Built

### Task 1: AnalyticsViewModel Comparison Logic
- Added `ComparisonResult` data class with `todayValue`, `averageValue`, `differencePercent`, `isImprovement`, `direction`
- Added `EyeConfidence` enum: `HIGH` (> 100 samples), `LOW` (> 20), `TRACKING` (<= 20)
- `screenTimeComparison`: today's screen time vs 7-day average, improvement = less time
- `blinkRateComparison`: today's blink rate vs 7-day average, improvement = higher rate
- `eyeHealthConfidence`: computed from total blink count across all aggregates
- `formatTime(ms)`: private helper converting milliseconds to "Xh Ym" format

### Task 2: InsightsScreen UI Components
- **InsightCard**: Reusable card showing comparison with directional arrow, percentage change, and context text. Shows "Calculating..." when insufficient data.
- **ConfidenceBadge**: Pill-shaped Surface with color-coded background and text. Green (HIGH), amber (LOW), gray (TRACKING).
- **Layout**: Insights section inserted between charts and camera section with section header "Insights"
- **Camera card header**: ConfidenceBadge added next to "Eye Care & Strain" title
- **BlinkRateLineChart**: Updated to accept confidence parameter, hides rate value with "Collecting data..." when TRACKING

## Deviations from Plan

None - plan executed exactly as written.

## Auth Gates

None encountered.

## Known Stubs

None - all comparison data flows from AnalyticsRepository through dailyAggregates to computed properties. "Calculating..." shown when insufficient data is intentional (minimum 2 days needed).

## Self-Check: PASSED

- [x] `ComparisonResult` data class exists in `AnalyticsViewModel.kt`
- [x] `EyeConfidence` enum exists in `AnalyticsViewModel.kt`
- [x] `screenTimeComparison`, `blinkRateComparison`, `eyeHealthConfidence` properties exist
- [x] `InsightCard` composable exists in `InsightsScreen.kt`
- [x] `ConfidenceBadge` composable exists in `InsightsScreen.kt`
- [x] Insights section visible between charts and camera in layout
- [x] Build succeeds: `./gradlew assembleDebug` BUILD SUCCESSFUL
- [x] All commits exist in git log

## Commits

| Hash | Message |
|------|---------|
| `9f3f761` | Add comparison logic and confidence calculation to AnalyticsViewModel |
| `9aa5e75` | Add comparative insight cards and confidence badge to InsightsScreen |
