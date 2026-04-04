---
gsd_state_version: 1.0
milestone: v3.0
milestone_name: Neo-Minimalist UI Redesign
status: phase_12_plan_3_complete
last_updated: "2026-04-05T00:20:00.000Z"
last_activity: 2026-04-05
progress:
  total_phases: 6
  completed_phases: 2
  total_plans: 9
  completed_plans: 9
---

# State: MindfulFlow

## Project Reference

- **Core Value:** Help users build healthier phone habits through awareness, timely interventions, and personalized AI guidance.
- **Stack:** Kotlin + Jetpack Compose + Firebase + CameraX + ML Kit (Face Mesh + Face Detection) + IMU Sensors + Gemini 2.5 Flash
- **Architecture:** MVVM, single-activity, manual DI, StateFlow
- **Milestone:** v3.0 Neo-Minimalist UI Redesign — complete visual and structural overhaul

## Current Position

Phase: Phase 12 — Screen Redesigns (Plans 1-3 complete)
Plan: 12-03 — PostureScreen + ProfileScreen Bento Layouts
Status: Phase 12 Plan 3 complete (PostureScreen + ProfileScreen redesigned)
Last activity: 2026-04-05 — Phase 12 Plan 3 complete (2 files, 548 lines added, 444 removed, build passes)

## Accumulated Context

### Key Decisions (v2.0)

| Decision | Rationale | Phase |
|----------|-----------|-------|
| Posture alert cooldown set to 10 minutes | Independent from threshold alert cooldown (5 min) — posture alerts are less frequent but more sustained | Phase 7 |
| Rising triple-tap haptic pattern for posture | Progressively stronger buzzes (100/150/200ms) feel corrective, distinct from existing patterns | Phase 7 |

### Key Decisions (v1.0)

| Decision | Rationale | Phase |
|----------|-----------|-------|
| UX redesign before analytics | Users won't engage with data if the experience is confusing | Phase 1 |
| Keep all existing features | They form the foundation; just need better integration | Phase 1 |
| AI-first app categorization with manual override | Reduces friction, user retains control | Phase 3 |
| Lightweight rewards only | Avoid gamification bloat, keep focus on awareness | Phase 4 |
| Onboarding-driven setup | Users need clear initial configuration for tracking thresholds | Phase 1 |
| Vico 3.0.3 upgrade from v1.15.0 | Already in version catalog, Compose-native, actively maintained | Phase 2 |
| WorkManager for daily aggregation | Doze-compatible, lifecycle-aware, replaces fragile timer logic | Phase 2 |
| Context-rich Gemini prompts | Generic AI output erodes trust; need actual user data in prompts | Phase 3 |
| Vico 3.x uses compose.cartesian (not core.cartesian) | API moved from core to compose package in v3.x; core artifact merged into compose | Phase 2 |
| Haptic responsibility in service layer, not UI component | Centralized control, single vibration source, easier to coordinate patterns | Phase 3 |
| Debounced DataStore writes (500ms) for drag saves | Avoid excessive I/O during continuous drag gestures | Phase 3 |
| Native Compose Animatable over Lottie for checkmark | Simpler, no external asset needed, fully self-contained | Phase 4 |
| Separate DataStore for encouragement tracking | Avoid coupling with existing app_categories preferences | Phase 4 |
| Extend ContextEngineService for posture (no new service) | Avoids duplicate camera conflicts, multiple notifications, battery overhead | Phase 5 |
| Interval-based sampling for posture (15s windows) | Continuous camera = catastrophic battery drain | Phase 5 |
| Calibration mandatory for posture scoring | Without baseline, scores are meaningless and users distrust the feature | Phase 6 |
| Posture quiet hours stored separately from screen time quiet hours | Allows independent configuration per feature | Phase 6 |

### Known Risks

1. **Onboarding drop-off** — Android permissions are aggressive; progressive requests + skip-with-defaults
2. **Notification fatigue** — Cap at 3-5/day, use haptic overlay nudges instead of push
3. **AI recommendation quality** — Feed actual user data into prompts, rate-limit, add feedback
4. **Overlay intrusiveness** — Minimal default state, auto-minimize during video, snooze option
5. **Screen time threshold tuning** — Research-backed presets + user config during onboarding
6. **Posture battery drain** — Continuous camera = 15-25%/hour; must use interval sampling (15s windows)
7. **Posture calibration trust** — Without baseline, scores are meaningless; calibration is mandatory
8. **Euler angle portrait mode quirks** — ML Kit Euler X/Y can appear inverted on some devices
9. **Camera contention** — Blink detection and posture detection share front camera; need merged analyzer or sequential sampling
10. **App size impact** — ML Kit Face Detection bundled adds ~6.9MB to APK

### v1.0 Pending Items

- OVERLAY-03: Haptic feedback on overlay nudge (Phase 3)
- OVERLAY-04: Drag-to-reposition overlay bubble (Phase 3)
- ANALYTICS-03: WorkManager pre-aggregation (Phase 2)
- AI-01: Personalized recommendations engine (Phase 3)
- AI-02: Exercise-specific AI suggestions (Phase 3)
- AI-03: Local heuristic fallback when Gemini unavailable (Phase 3)
- AI-05: Rate-limited recommendations (Phase 3)

### v2.0 Pending Items

- ANAL-01: Daily posture score (0-100) (Phase 8)
- ANAL-02: Posture trend chart (Phase 8)
- ANAL-03: AI posture insights (Phase 8)
- INT-03: Posture section on Insights page (Phase 8)

### v2.0 Roadmap Summary

| Phase | Name | Requirements | Status |
|-------|------|-------------|--------|
| 5 | Detection Engine | DET-01–05, INT-01 (6) | Complete |
| 6 | Calibration & UX | CAL-01–03, OVERLAY-P01, INT-02 (5) | Complete |
| 7 | Alerts & Interventions | ALERT-01–04 (4) | Complete |
| 8 | Analytics & Insights | ANAL-01–03, INT-03 (4) | Not started |

### v3.0 Decisions

| Decision | Rationale | Phase |
|----------|-----------|-------|
| LazyColumn as root instead of BentoGrid component | SCRN-06 requires vertical scrolling; LazyColumn is the Compose standard for scrollable lists | Phase 12 |
| Private checkPermission to avoid conflict with ProfileScreen | Both files defined same function name causing compilation error | Phase 12 |
| Feature toggles removed from ProfileScreen | Toggles belong on dedicated feature pages, not profile — cleaner separation of concerns | Phase 12 |

### v3.0 Roadmap Summary

| Phase | Name | Requirements | Status |
|-------|------|-------------|--------|
| 9 | Theme Foundation | THEME-01–05 (5) | Not started |
| 10 | Shared Components | BENTO-01–07 (7) | Not started |
| 11 | Navigation Restructure | NAV-01–05 (5) | Not started |
| 12 | Screen Redesigns | SCRN-01–06 (6) | Plans 1-3/3 complete |
| 13 | Bubble Overlay Redesign | OVERLAY-V3-01–05 (5) | Not started |
| 14 | Illustrations & Polish | ILLUS-01–06 (6) | Not started |

---

*State updated: Phase 12 Plan 1 complete — HomeScreen redesigned as bento grid.*
*Last updated: 2026-04-05*
