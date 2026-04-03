---
gsd_state_version: 1.0
milestone: v2.0
milestone_name: Posture Monitoring
status: defining_requirements
last_updated: "2026-04-03T00:00:00.000Z"
progress:
  total_phases: 0
  completed_phases: 0
  total_plans: 0
  completed_plans: 0
  percent: 0
---

# State: MindfulFlow

## Project Reference

- **Core Value:** Help users build healthier phone habits through awareness, timely interventions, and personalized AI guidance.
- **Stack:** Kotlin + Jetpack Compose + Firebase + CameraX + ML Kit (Face Mesh + Face Detection) + IMU Sensors + Gemini 2.5 Flash
- **Architecture:** MVVM, single-activity, manual DI, StateFlow

## Current Position

Phase: Not started (defining requirements)
Plan: —
Status: Defining requirements
Last activity: 2026-04-03 — Milestone v2.0 Posture Monitoring started

## Accumulated Context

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

### Known Risks

1. **Onboarding drop-off** — Android permissions are aggressive; progressive requests + skip-with-defaults
2. **Notification fatigue** — Cap at 3-5/day, use haptic overlay nudges instead of push
3. **AI recommendation quality** — Feed actual user data into prompts, rate-limit, add feedback
4. **Overlay intrusiveness** — Minimal default state, auto-minimize during video, snooze option
5. **Screen time threshold tuning** — Research-backed presets + user config during onboarding
6. **Posture battery drain** — Continuous camera = 15-25%/hour; must use interval sampling (15s windows)
7. **Posture calibration trust** — Without baseline, scores are meaningless; calibration is mandatory
8. **Euler angle portrait mode quirks** — ML Kit Euler X/Y can appear inverted on some devices

### v1.0 Pending Items

- OVERLAY-03: Haptic feedback on overlay nudge (Phase 3)
- OVERLAY-04: Drag-to-reposition overlay bubble (Phase 3)
- ANALYTICS-03: WorkManager pre-aggregation (Phase 2)
- AI-01: Personalized recommendations engine (Phase 3)
- AI-02: Exercise-specific AI suggestions (Phase 3)
- AI-03: Local heuristic fallback when Gemini unavailable (Phase 3)
- AI-05: Rate-limited recommendations (Phase 3)

---

*State reset for v2.0 Posture Monitoring milestone.*
*Last updated: 2026-04-03*
