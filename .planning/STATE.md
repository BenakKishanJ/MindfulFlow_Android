# State: MindfulFlow

## Project Reference

- **Core Value:** Help users build healthier phone habits through awareness, timely interventions, and personalized AI guidance.
- **Stack:** Kotlin + Jetpack Compose + Firebase + CameraX + ML Kit + Gemini 2.5 Flash
- **Architecture:** MVVM, single-activity, manual DI, StateFlow

## Current Position

- **Phase:** Not started
- **Plan:** Not started
- **Status:** Roadmap created, awaiting execution
- **Progress:** [░░░░░░░░░░] 0/4 phases

| Phase | Status | Progress |
|-------|--------|----------|
| 1. Foundation & Onboarding | Not started | 0/8 criteria |
| 2. Analytics & Charts | Not started | 0/5 criteria |
| 3. AI Enhancement & Haptics | Not started | 0/6 criteria |
| 4. Polish & Rewards | Not started | 0/3 criteria |

## Performance Metrics

- **Requirements mapped:** 39/39 (100%)
- **Phases planned:** 4
- **Success criteria defined:** 22
- **Plans completed:** 0/4

## Accumulated Context

### Key Decisions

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

### Research Flags

- **Phase 3:** Needs research — Gemini prompt engineering with user data context, confidence scoring for app categorization, local heuristic fallback design
- **Phase 4:** Light research — Lottie animation asset creation

### Known Risks

1. **Onboarding drop-off** — Android permissions are aggressive; progressive requests + skip-with-defaults
2. **Notification fatigue** — Cap at 3-5/day, use haptic overlay nudges instead of push
3. **AI recommendation quality** — Feed actual user data into prompts, rate-limit, add feedback
4. **Overlay intrusiveness** — Minimal default state, auto-minimize during video, snooze option
5. **Screen time threshold tuning** — Research-backed presets + user config during onboarding

### Gaps to Address

1. Gemini API cost modeling (needed before Phase 3)
2. Adaptive threshold algorithm design (needed by end of Phase 1)
3. Pricing model decision (needed before Phase 4)

## Session Continuity

- **Roadmap created:** 2026-03-29
- **Next action:** `/gsd-plan-phase 1` — Plan Phase 1: Foundation & Onboarding
- **Artifacts:** ROADMAP.md, REQUIREMENTS.md (traceability), PROJECT.md

---

*State initialized alongside roadmap creation.*
*Last updated: 2026-03-29*
