# Phase 22: Per-App Timer & Classification Fix - Context

## Phase Overview
Fix app classification and implement per-app timer that tracks time spent in current foreground distraction app, triggering Matrix overlay when that specific app exceeds threshold.

## Domain
Real-time per-app tracking for Matrix intervention trigger.

<decisions>

## Implementation Decisions

### D-01: Real-Time Tracking (CRITICAL)
- **D-01:** Track in REAL-TIME even when user is IN an app
- Use UsageStatsManager to get current foreground app time
- Poll every 5 seconds to update both:
  - Distraction timer (for Matrix trigger)
  - Next posture/eye tracking session

### D-02: Integrate with ContextEngine
- **D-02:** ContextEngineService should poll UsageStats while tracking
- When user is in a distraction app → update distraction time in real-time
- Use UsageStats.getTotalTimeInForeground() for accurate time

### D-03: Matrix Trigger
- **D-03:** Matrix triggers when UsageStats shows distraction time > threshold
- Uses device's actual usage data, not timer-based
- Example: YouTube used for 15+ minutes (real-time from UsageStats) → Matrix overlay

### D-04: Timer Display
- **D-04:** Bubble shows real-time distraction time from UsageStats
- Format: "Distraction: 2h 15m" (real-time from device)

### D-05: Next Tracking Session
- **D-05:** While user is in any app (distraction or not), track elapsed time
- When user exits app OR after threshold time → trigger posture/eye scan

### D-06: App Classification Fix
- **D-06:** Fix getCategory() to check KNOWN_APP_CATEGORIES as fallback
- Ensure apps are categorized as DIST/PROD/UTILITY

</decisions>

<canonical_refs>

## Canonical References

- `app/src/main/java/com/example/mindfulflow/services/OverlayService.kt` - Matrix overlay trigger logic
- `app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt` - Timer tracking
- `app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt` - getCategory() fix
- `app/src/main/java/com/example/mindfulflow/InterventionManager.kt` - State

</canonical_refs>

<code_context>

## Current Issues (to fix)

### Issue 1: getCategory() returns UTILITY
**Problem:** AppCategoryRepository.getCategory() returns CATEGORY_UTILITY as default
**Root Cause:** Only checks DataStore, doesn't use KNOWN_APP_CATEGORIES fallback map
**Fix:** Check local map first before DataStore

### Issue 2: Combined time tracked, not per-app
**Problem:** distractionTimeMinutes accumulates across ALL distraction apps
**Root Cause:** No per-app tracking - timer never resets on app switch
**Fix:** Track current app time separately in InterventionManager

### Issue 3: Matrix uses combined time
**Problem:** Matrix overlay triggers on total distraction time, not current app
**Fix:** Change trigger to check currentAppTimeMinutes >= threshold

</code_context>

<specifics>

## Specific Implementation

### Timer Flow
1. On app switch TO distraction app → start tracking that app's time
2. Every interval → increment current app's time
3. On app switch FROM distraction → stop tracking (keep time saved)
4. On app switch TO another distraction → continue from previous

### Bubble Display
- Show: "Current: YouTube 12m / 15m" (current app / threshold)
- Below: "Total: 2h 15m" (total screen time)

### Matrix Trigger
- Only triggers when current distraction app time > threshold
- Shows which app in the overlay message

</specifics>

<deferred>

## Deferred Ideas

- Per-app historical data (later phase)
- Category learning from usage patterns (AI categorization)

</deferred>

---

*Phase: 22-per-app-timer*
*Context gathered: 2026-04-11*