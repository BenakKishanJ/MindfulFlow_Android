# Plan: Phase 1 - Foundation & Onboarding

**Phase:** 01-foundation-onboarding
**Goal:** Users experience a clean, guided first-launch that sets up tracking, thresholds, permissions, and app categorization — then the app fades into the background and guides their day.
**Requirements:** 22 (ONBOARD-01..05, TRACK-01..05, EYE-01..02, EYE-04, OVERLAY-01..02, OVERLAY-05..06, CATEGOR-02, UX-01..04)
**Success Criteria:** 8
**Created:** 2026-03-29

---

## Task Breakdown

### Task 1: Visual Redesign — Color Palette & Theme

**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/theme/Color.kt`
- `app/src/main/java/com/example/mindfulflow/ui/theme/Theme.kt`
- `app/src/main/java/com/example/mindfulflow/ui/theme/Type.kt`

**What to do:**
1. Replace purple/pink Material3 default colors with soft greens + warm neutrals palette
2. Define new color tokens: `SageGreen`, `Cream`, `WarmGray`, `SoftWhite`, `MutedGreen`
3. Update `LightColorScheme` and `DarkColorScheme` in Theme.kt to use new palette
4. Keep dynamic color support on Android 12+ (existing code)
5. Keep system font (no custom typeface)
6. Update all hardcoded category colors in existing code to use theme colors:
   - Distraction → warm red tint (not harsh red)
   - Productivity → soft blue tint
   - Utility → neutral gray
7. Set default corner radius pattern to 12-16dp across all cards

**Acceptance:**
- App builds and runs with new green/neutral palette
- Dynamic color still works on Android 12+
- No purple/pink colors visible in the app
- Cards use 12-16dp rounded corners

---

### Task 2: Threshold Storage in AppCategoryRepository

**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt`

**What to do:**
1. Add DataStore keys for threshold configuration:
   - `THRESHOLD_PRESET_KEY` (Strict/Moderate/Relaxed)
   - `THRESHOLD_DISTRACTION_KEY` (minutes for distraction apps)
   - `THRESHOLD_TOTAL_KEY` (minutes total daily limit)
   - `QUIET_HOURS_START_KEY` / `QUIET_HOURS_END_KEY`
   - `DAILY_NUDGE_CAP_KEY` (max nudges per day, default 5)
2. Add `saveThresholdPreset(preset: String)` function
3. Add `getThresholdPreset(): Flow<String>` function
4. Add `getThresholdMinutes(): Flow<Int>` function
5. Add `saveCustomThreshold(distractionMinutes: Int, totalMinutes: Int)` function
6. Add `getQuietHours(): Flow<Pair<Int, Int>>` function
7. Add `getNudgeCap(): Flow<Int>` function

**Acceptance:**
- Threshold presets can be saved and loaded from DataStore
- Custom thresholds can override preset values
- Quiet hours configuration persists
- Nudge cap configuration persists

---

### Task 3: Onboarding ViewModel

**Files to create:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/OnboardingViewModel.kt`

**What to do:**
1. Create `OnboardingViewModel` extending `ViewModel`
2. Expose `StateFlow<OnboardingState>` with state: `Welcome`, `Permissions`, `Thresholds`, `CategorizationReview`, `Complete`
3. Add `completeOnboarding()` function that saves completion flag to DataStore via `AppCategoryRepository`
4. Add `saveThresholdPreset(preset: String)` function
5. Add `saveCustomThresholds(distractionMinutes: Int, totalMinutes: Int)` function
6. Add `grantPermission(permission: String)` function to track which permissions were granted
7. Add `skipPermission(permission: String)` function for denied permissions
8. Track which permissions were granted/denied for graceful degradation

**Acceptance:**
- ViewModel exposes onboarding state as StateFlow
- Threshold configuration saves correctly
- Permission tracking works
- Completion flag saves to DataStore

---

### Task 4: Onboarding Screen — Welcome

**Files to create:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/OnboardingScreen.kt`

**What to do:**
1. Create `OnboardingScreen` composable with `HorizontalPager` (4 pages)
2. Page 1 (Welcome): App purpose + key benefits
   - Headline: "Build healthier phone habits"
   - Subtitle explaining what MindfulFlow does
   - 3 benefit cards: "Track screen time", "Protect your eyes", "Get personalized coaching"
   - "Get Started" button advances to Permissions page
3. Page 2 (Permissions): Progressive permission requests
   - For each permission (Usage Stats → Camera → Overlay):
     - Show explanation card: icon + title + brief "why we need this"
     - "Grant Permission" button triggers system dialog
     - "Skip for now" button continues with reduced features
     - Visual indicator showing progress (1/3, 2/3, 3/3)
   - After all 3, "Continue" button advances to Thresholds
4. Page 3 (Thresholds): Alert configuration
   - Preset selector: Strict / Moderate / Relaxed (radio-style)
   - Show what each preset means (e.g., "Moderate: 30 min social, 2 hrs total")
   - "Customize" button expands per-category minute inputs
   - Quiet hours toggle with time pickers (default: 10pm-7am)
   - "Continue" button advances to Categorization Review
5. Page 4 (Categorization Review): AI-generated app categories
   - List of installed apps with their AI-assigned categories
   - Each row has category chips: Distraction / Productivity / Utility
   - Tap to change category for any app
   - Low-confidence apps flagged with "Review suggested" badge
   - "Finish Setup" button completes onboarding
6. Page indicator dots at bottom
7. No skip option — user must complete all 4 pages

**Acceptance:**
- HorizontalPager with 4 swipeable pages
- Welcome page communicates app purpose and benefits
- Permission page explains each permission before requesting
- Threshold page has presets + custom override + quiet hours
- Categorization review shows apps with changeable categories
- Completion saves flag to DataStore
- No skip button anywhere

---

### Task 5: Onboarding Integration in MainActivity

**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/MainActivity.kt`

**What to do:**
1. Add onboarding check in `MindfulFlowApp()` before auth check
2. Read `isOnboardingComplete` from `AppCategoryRepository` via `LaunchedEffect`
3. Conditional routing order: Onboarding → Auth → Main NavHost
4. Pass `OnboardingViewModel` to `OnboardingScreen`
5. After onboarding completes, transition to auth check (existing flow)
6. Ensure `ContextEngineService` only starts after onboarding is complete

**Acceptance:**
- First launch shows onboarding flow
- Subsequent launches skip onboarding (DataStore flag)
- Auth check still works after onboarding
- Service doesn't start until onboarding is complete

---

### Task 6: Threshold-Based Alerts in ContextEngineService

**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt`

**What to do:**
1. Read threshold configuration from `AppCategoryRepository` in `onCreate()`
2. Track accumulated distraction time per session
3. When distraction time exceeds threshold, trigger notification
4. Respect quiet hours: don't send notifications during configured quiet hours
5. Cap daily nudges: track notification count, stop after reaching cap (default 5)
6. Reset daily counter at midnight
7. Use existing notification channel or create new one for threshold alerts

**Acceptance:**
- Notification fires when distraction time exceeds threshold
- No notifications during quiet hours
- Max 5 nudges per day (configurable)
- Notification counter resets at midnight

---

### Task 7: Enhanced Bubble Overlay

**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/components/MindfulBubble.kt`
- `app/src/main/java/com/example/mindfulflow/services/OverlayService.kt`

**What to do:**
1. Update `MindfulBubble` collapsed state to show:
   - Daily screen time counter (text overlay on bubble)
   - Eye health status indicator (small dot: green/yellow/red)
   - Snooze button in expanded view
2. Add snooze functionality:
   - `snoozeOverlay(durationMinutes: Int)` saves snooze end time to DataStore
   - Overlay hides during snooze period
   - Overlay reappears after 30 minutes
3. Add auto-minimize on fullscreen apps:
   - In `OverlayService`, detect when foreground app is fullscreen (check `WindowManager.LayoutParams.FLAG_FULLSCREEN` or package name list: YouTube, Netflix, games)
   - Hide overlay when fullscreen app detected
   - Show overlay again when user leaves fullscreen app
4. Add haptic + visual nudge:
   - When threshold exceeded, trigger `VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)`
   - Bubble pulses with animation (scale up/down briefly)
   - Bubble color changes to alert color temporarily
5. Keep existing drag-to-reposition functionality

**Acceptance:**
- Bubble shows screen time counter and eye health indicator
- Snooze hides overlay for 30 minutes
- Overlay auto-hides during fullscreen apps
- Haptic + visual nudge triggers on threshold exceeded
- Drag-to-reposition still works

---

### Task 8: Graceful Degradation for Denied Permissions

**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt`
- `app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt`

**What to do:**
1. **No camera permission:**
   - In `ContextEngineService`, skip blink analysis if camera permission denied
   - In `HomeScreen`, show "Eye tracking unavailable — enable camera in settings" message
   - Show manual eye break reminder toggle as alternative
2. **No usage stats permission:**
   - Existing `PermissionRequestCard` in HomeScreen already handles this
   - Ensure it shows helpful guidance text
3. **No overlay permission:**
   - App works without bubble overlay
   - Show "Enable overlay in settings" option in Profile screen
4. **Offline state:**
   - Use cached DataStore data when no network
   - Show "Offline — using cached data" indicator

**Acceptance:**
- App doesn't crash when any permission is denied
- Helpful messages guide users to enable permissions
- Manual eye break reminders work without camera
- App functions with cached data when offline

---

### Task 9: Empty States for All Screens

**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt`
- `app/src/main/java/com/example/mindfulflow/ui/screens/InsightsScreen.kt`
- `app/src/main/java/com/example/mindfulflow/ui/screens/ExercisesScreen.kt`
- `app/src/main/java/com/example/mindfulflow/ui/screens/ChatbotScreen.kt`
- `app/src/main/java/com/example/mindfulflow/ui/screens/ProfileScreen.kt`

**What to do:**
1. **HomeScreen:** Already has "No screen time data available" — enhance with guidance ("Start tracking to see your usage")
2. **InsightsScreen:** Empty state with "Tracking data will appear here after a day of use"
3. **ExercisesScreen:** Keep existing content (exercise videos should always show)
4. **ChatbotScreen:** Empty state with greeting and suggested prompts ("Ask me about your screen time habits")
5. **ProfileScreen:** Empty state for unconfigured profile fields

**Acceptance:**
- No screen shows a blank/empty state without guidance
- Empty states are helpful and actionable
- Consistent styling across all empty states

---

### Task 10: Privacy Transparency in Onboarding

**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/OnboardingScreen.kt`

**What to do:**
1. Add brief privacy note on Welcome screen: "Your data stays on your device. We only sync app categories to the cloud."
2. Add privacy note on Permissions page: "You can revoke any permission at any time from your device settings."
3. Add privacy note on Thresholds page: "Your usage data is processed locally and never leaves your device."
4. Keep notes brief — not a legal page, just transparent communication

**Acceptance:**
- Privacy notes visible on relevant onboarding pages
- Notes are brief and user-friendly
- No separate privacy policy page needed for v1

---

## Execution Order

```
Task 1 (Theme) ──────────────────────────────────────┐
Task 2 (Threshold Storage) ──────────────────────────┤
Task 3 (Onboarding VM) ──────────────────────────────┤
                                                     ├── Task 4 (Onboarding Screen)
                                                     ├── Task 5 (MainActivity Integration)
                                                     ├── Task 6 (Threshold Alerts)
                                                     ├── Task 7 (Overlay Enhancements)
                                                     ├── Task 8 (Graceful Degradation)
                                                     ├── Task 9 (Empty States)
                                                     └── Task 10 (Privacy Notes)
```

**Wave 1 (parallel):** Tasks 1, 2, 3 — Foundation work (theme, storage, ViewModel)
**Wave 2 (parallel):** Tasks 4, 5, 6, 7, 8, 9, 10 — Feature implementation (all depend on Wave 1)

## Risk Assessment

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| Onboarding complexity | Medium | High | Keep pages simple, HorizontalPager is well-documented |
| Permission request failures | Medium | Medium | Graceful degradation built into design |
| Overlay fullscreen detection | Low | Medium | Use package name list as fallback |
| Threshold tuning | High | Medium | Use presets, let users customize |

## Verification Checklist

- [ ] Onboarding flow shows 4 pages on first launch
- [ ] No skip option exists
- [ ] Permissions requested in order: Usage Stats → Camera → Overlay
- [ ] Each permission has explanation before system prompt
- [ ] App continues with reduced features when permission denied
- [ ] Threshold presets (Strict/Moderate/Relaxed) configurable
- [ ] Custom threshold override available
- [ ] Moderate preset is default
- [ ] Quiet hours respected (no alerts during configured time)
- [ ] Daily nudge cap enforced (max 5)
- [ ] Bubble shows screen time + eye health + snooze
- [ ] 30-minute snooze works
- [ ] Overlay auto-minimizes during fullscreen apps
- [ ] Haptic + visual nudge on threshold exceeded
- [ ] Cat mascots still visible (temporary)
- [ ] Green/neutral color palette applied throughout
- [ ] System font used (no custom typeface)
- [ ] 12-16dp rounded corners on cards
- [ ] All screens have proper empty states
- [ ] Privacy notes visible on onboarding pages
- [ ] App works offline with cached data
- [ ] App doesn't crash when any permission is denied
