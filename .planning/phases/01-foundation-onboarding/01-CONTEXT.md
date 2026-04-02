# Phase 01: Foundation & Onboarding - Context

**Gathered:** 2026-03-29
**Status:** Ready for planning

<domain>
## Phase Boundary

This phase delivers: a clean visual redesign of the entire app, a 4-screen onboarding flow that runs on first launch (no skip), progressive permission requests with explanations, threshold-based alert configuration with presets + custom override, AI categorization review during onboarding, enhanced bubble overlay with minimal state (screen time + eye health + snooze), and graceful degradation when permissions are denied.

All existing features stay — they just need better integration and visual polish.

</domain>

<decisions>
## Implementation Decisions

### Onboarding Flow
- **D-01:** 4-screen onboarding flow: Welcome (app purpose + key benefits) → Permissions → Thresholds → Categorization Review
- **D-02:** No skip option — users must complete onboarding before using the app
- **D-03:** Onboarding lives in `MainActivity` as a conditional route before the main NavHost (same pattern as AuthScreen gating)
- **D-04:** Onboarding completion tracked via DataStore boolean flag

### Permission Flow
- **D-05:** Request order: Usage Stats → Camera → Overlay (in order of core importance)
- **D-06:** Explain-before-request pattern: show a brief explanation screen WHY the permission is needed before the system prompt appears
- **D-07:** If user denies a permission, app continues with reduced features — no blocking

### Threshold Configuration
- **D-08:** Preset + custom override: start with Strict/Moderate/Relaxed presets, allow per-category customization
- **D-09:** Moderate is the default preset if user doesn't customize
- **D-10:** Thresholds stored in DataStore, synced to Firestore for cross-device consistency

### Visual Redesign
- **D-11:** Color palette: soft greens + warm neutrals (sage, cream, soft gray) — Headspace-like calm aesthetic
- **D-12:** Typography: system font (default Android font) — no custom typeface dependency
- **D-13:** Corner radius: 12-16dp for cards and components — soft, approachable
- **D-14:** Cat mascot images stay as temporary placeholders — will be replaced later
- **D-15:** Dynamic color support on Android 12+ stays (already in Theme.kt)
- **D-16:** Remove default purple/pink Material3 colors — replace with green/neutral palette

### Overlay Enhancements
- **D-17:** Minimal collapsed state shows: daily screen time counter, eye health status, snooze button
- **D-18:** Snooze duration: 30 minutes
- **D-19:** Auto-minimize on fullscreen/video apps (detect via `WindowManager.LayoutParams.FLAG_FULLSCREEN` or package name matching)
- **D-20:** Nudge style: haptic + visual (bubble pulses with VibrationEffect when threshold exceeded)
- **D-21:** Drag-to-reposition already works — keep existing implementation

### Graceful Degradation
- **D-22:** No camera permission → manual eye break reminders instead of blink tracking
- **D-23:** No usage stats permission → no screen time data, show permission request card on home screen (existing pattern)
- **D-24:** No overlay permission → app works without bubble, user can enable later from settings

### Empty States
- **D-25:** All screens need proper empty states with helpful guidance (no blank screens)
- **D-26:** Offline state indicated with cached data (existing DataStore-first pattern supports this)

### the agent's Discretion
- **D-27:** Onboarding screen animations (page transitions, entrance animations) — planner can decide standard Compose patterns
- **D-28:** Exact shade values for green/neutral palette — planner can research and pick specific hex values
- **D-29:** Threshold preset values (exact minutes for Strict/Moderate/Relaxed) — use research-backed defaults

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Project Context
- `.planning/PROJECT.md` — Full project vision, constraints, key decisions
- `.planning/ROADMAP.md` — Phase 1 goal, requirements, success criteria
- `.planning/REQUIREMENTS.md` — 22 v1 requirements for this phase (ONBOARD, TRACK, EYE, OVERLAY, CATEGOR, UX categories)

### Phase Requirements
- `.planning/ROADMAP.md` §Phase 1 — 8 success criteria for this phase
- `.planning/research/SUMMARY.md` — Research findings and phase implications
- `.planning/research/PITFALLS.md` — 8 pitfalls to avoid (onboarding drop-off, notification fatigue, overlay intrusiveness, etc.)

### Existing Code
- `app/src/main/java/com/example/mindfulflow/MainActivity.kt` — Current auth gating pattern (onboarding will use same conditional routing)
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt` — Current home screen (needs visual redesign)
- `app/src/main/java/com/example/mindfulflow/ui/components/MindfulBubble.kt` — Current bubble overlay (needs minimal state + snooze)
- `app/src/main/java/com/example/mindfulflow/ui/theme/Theme.kt` — Current color scheme (needs green/neutral palette)
- `app/src/main/java/com/example/mindfulflow/ui/theme/Color.kt` — Color definitions (needs new palette)
- `app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt` — Existing DataStore/Firestore persistence (thresholds will use same pattern)

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `MindfulBottomBar` — Bottom navigation in MainActivity, keep as-is (5 tabs)
- `AppCategoryRow` — App list row with category override in HomeScreen, keep but restyle
- `CategoryBarGraph` — Screen time breakdown bar chart in HomeScreen, keep but restyle
- `PermissionRequestCard` — Existing permission card in HomeScreen, can be adapted for onboarding
- `InterventionManager` — Singleton for global state, already used by bubble overlay
- `AppCategoryRepository` — DataStore + Firestore persistence, pattern for storing thresholds
- `AuthScreen` — Conditional routing pattern that onboarding will mirror
- `formatTime()` — Utility function for formatting milliseconds, reusable
- `TimeSpan` enum — Existing time span selector, may be useful for threshold config

### Established Patterns
- StateFlow + collectAsState() for all ViewModel state observation
- Manual DI (no Hilt/Koin) — dependencies instantiated inline
- Sealed class `Screen` for navigation routes
- DataStore for local persistence, Firestore for cloud sync
- Compose `remember { mutableStateOf() }` for local UI state
- `LaunchedEffect(Unit)` for one-time side effects
- `viewModel()` factory for ViewModel instantiation in Composables

### Integration Points
- `MainActivity.kt` — Add onboarding conditional route before auth check (order: onboarding → auth → main)
- `MindfulBubble.kt` — Add snooze state, minimal display mode, haptic nudges
- `AppCategoryRepository.kt` — Add threshold storage methods (save/load presets)
- `OverlayService.kt` — Add auto-minimize logic for fullscreen apps
- `ContextEngineService.kt` — Add threshold-based alert triggering

</code_context>

<specifics>
## Specific Ideas

- Onboarding uses `HorizontalPager` (built into Compose Foundation — no new dependency needed)
- Permission explanations should be brief, user-friendly — not technical jargon
- Threshold presets should have descriptive names users understand (e.g., "Strict: 30 min social, 2 hrs total" not "Strict: 1800s")
- The bubble overlay already has drag-to-reposition — just enhance, don't rebuild
- Cat mascots are temporary — don't invest in new mascot assets during this phase
- Privacy transparency should be woven into onboarding, not a separate legal page

</specifics>

<deferred>
## Deferred Ideas

- Heavy gamification (points, achievements, leaderboards) — Phase 4, lightweight only
- Social/community features — Out of scope
- Custom mascot replacement — Future phase
- Adaptive thresholds that learn from user data — Phase 2 (v2)
- Focus mode sessions — Phase 2 (v2)
- Breathing exercises — Phase 2 (v2)

</deferred>

---

*Phase: 01-foundation-onboarding*
*Context gathered: 2026-03-29*
