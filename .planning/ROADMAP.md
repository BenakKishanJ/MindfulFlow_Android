# Roadmap: MindfulFlow

**Created:** 2026-03-29
**Granularity:** Coarse (4 phases v1, 4 phases v2)
**Coverage:** 39/39 v1 requirements mapped ✓ | 19/19 v2 requirements mapped ✓

---

## Phases

- [x] **Phase 1: Foundation & Onboarding** — Clean redesign, guided first-launch experience, threshold config, permissions, app categorization review (completed 2026-04-02)
- [x] **Phase 2: Analytics & Charts** — Vico trend charts, WorkManager aggregation, comparative insights (completed 2026-04-02)
- [ ] **Phase 3: AI Enhancement & Haptics** — AI-first categorization, contextual recommendations, enhanced overlay with haptic nudges
- [x] **Phase 4: Polish & Rewards** — Lottie animations, streak indicators, final UX polish (completed 2026-04-03)

---

## Phase Details

### Phase 1: Foundation & Onboarding

**Goal**: Users experience a clean, guided first-launch that sets up tracking, thresholds, permissions, and app categorization — then the app fades into the background and guides their day.

**Depends on**: Nothing (first phase)

**Requirements**: ONBOARD-01, ONBOARD-02, ONBOARD-03, ONBOARD-04, ONBOARD-05, TRACK-01, TRACK-02, TRACK-03, TRACK-04, TRACK-05, EYE-01, EYE-02, EYE-04, OVERLAY-01, OVERLAY-02, OVERLAY-05, OVERLAY-06, CATEGOR-02, UX-01, UX-02, UX-03, UX-04

**Success Criteria** (what must be TRUE):
1. User sees a 3-4 screen onboarding flow on first launch explaining app purpose, can skip with sensible defaults applied
2. User configures screen time alert presets (Strict/Moderate/Relaxed) during onboarding and can adjust later from settings
3. User grants required permissions progressively during onboarding with clear explanations for each
4. User reviews AI-generated app categorizations and can override during onboarding
5. User sees daily screen time per app on home screen and receives threshold-based alerts respecting quiet hours and notification caps
6. User sees blink rate status on home screen and receives eye break reminders, with graceful degradation when camera denied
7. User sees a minimal bubble overlay showing daily screen time counter, time remaining before alert, and eye health status — can snooze temporarily, overlay auto-minimizes during fullscreen apps
8. App uses clean & minimal visual design (Headspace/Apple Health aesthetic) with proper empty states, privacy transparency during onboarding, and offline caching

**Plans**: TBD

**UI hint**: yes

---

### Phase 2: Analytics & Charts

**Goal**: Users can see historical trends and comparative insights that prove tracking is working and help them understand their patterns over time.

**Depends on**: Phase 1

**Requirements**: ANALYTICS-01, ANALYTICS-02, ANALYTICS-03, ANALYTICS-04, EYE-03

**Success Criteria** (what must be TRUE):
1. User views historical trend charts for screen time with daily/weekly/monthly timeframes
2. User views historical trend charts for blink rate with the same timeframes
3. Analytics data loads instantly from pre-aggregated daily data (WorkManager), not computed on demand
4. User sees comparative insights like "You used 2hrs more today vs your 7-day average"
5. Eye health data shows confidence levels, hiding indicators when confidence is too low

**Plans**: 3 plans

Plans:
- [x] 02-01-PLAN.md — Data foundation: Vico upgrade, AnalyticsRepository, WorkManager aggregation (completed 2026-04-02)
- [x] 02-02-PLAN.md — Chart UI: AnalyticsViewModel, InsightsScreen with bar/line charts
- [x] 02-03-PLAN.md — Comparative insights and eye health confidence badges (completed 2026-04-02)

**UI hint**: yes

---

### Phase 3: AI Enhancement & Haptics

**Goal**: The app becomes an intelligent companion — auto-categorizing apps with confidence, delivering context-aware recommendations grounded in the user's actual data, and providing haptic nudges through an enhanced overlay.

**Depends on**: Phase 2

**Requirements**: CATEGOR-01, CATEGOR-03, CATEGOR-04, OVERLAY-03, OVERLAY-04, AI-01, AI-02, AI-03, AI-04, AI-05

**Success Criteria** (what must be TRUE):
1. AI auto-categorizes installed apps as productive/distraction/utility with confidence scores, flagging low-confidence categorizations for user review
2. User overrides improve future categorization accuracy
3. User receives personalized recommendations based on their screen time, blink rate, and exercise data — including specific exercise suggestions from the exercises page
4. Recommendations degrade gracefully to local heuristics when Gemini API is unavailable and are rate-limited (not every session)
5. User can give thumbs up/down on recommendations to improve future suggestions
6. Overlay triggers haptic feedback when nudging user, bubble is drag-to-repositionable

**Plans**: 5 plans

Plans:
- [x] 03-01-PLAN.md — AI App Categorization Engine (Gemini + local fallback, onboarding integration) (completed 2026-04-03)
- [ ] 03-02-PLAN.md — AI Recommendation Engine (personalized suggestions, rate limiting, local fallback)
- [ ] 03-03-PLAN.md — Recommendation UI & Feedback (card component, thumbs up/down, home screen)
- [ ] 03-04-PLAN.md — Enhanced Overlay & Haptics (waveform patterns, drag-to-reposition, position persistence)
- [ ] 03-05-PLAN.md — Integration & Verification (build check, human verification)

**UI hint**: yes

---

### Phase 4: Polish & Rewards

**Goal**: Users receive lightweight visual encouragement for staying within limits, with polished animations and micro-interactions that reinforce healthy habits without gamification bloat.

**Depends on**: Phase 3

**Requirements**: REWARD-01, REWARD-02, REWARD-03

**Success Criteria** (what must be TRUE):
1. User receives animated visual encouragement when staying within screen time limits
2. User sees a streak indicator for consecutive days within limits
3. All reward feedback is visual/animation only — no points, achievements, or leaderboards

**Plans**: 3 plans

Plans:
- [x] 04-01-PLAN.md — Lottie dependency + StreakRepository (streak calculation from DailyAggregate data)
- [x] 04-02-PLAN.md — StreakIndicator UI + HomeScreen integration (streak display in dashboard header)
- [x] 04-03-PLAN.md — Encouragement animation + HomeScreen wiring (within-limit celebration, once-per-day)

**UI hint**: yes

---

## Progress Table

| Phase | Plans Complete | Status | Completed |
|-------|----------------|--------|-----------|
| 1. Foundation & Onboarding | 1/1 | Complete   | 2026-04-02 |
| 2. Analytics & Charts | 3/3 | Complete | 2026-04-02 |
| 3. AI Enhancement & Haptics | 1/5 | Executing | - |
| 4. Polish & Rewards | 3/3 | Complete   | 2026-04-03 |

---

## Coverage Validation

| Category | Requirements | Phase | Count |
|----------|-------------|-------|-------|
| Onboarding | ONBOARD-01 through ONBOARD-05 | Phase 1 | 5 |
| Screen Time | TRACK-01 through TRACK-05 | Phase 1 | 5 |
| Eye Health | EYE-01, EYE-02, EYE-04 | Phase 1 | 3 |
| Eye Health | EYE-03 | Phase 2 | 1 |
| Bubble Overlay | OVERLAY-01, OVERLAY-02, OVERLAY-05, OVERLAY-06 | Phase 1 | 4 |
| Bubble Overlay | OVERLAY-03, OVERLAY-04 | Phase 3 | 2 |
| App Categorization | CATEGOR-02 | Phase 1 | 1 |
| App Categorization | CATEGOR-01, CATEGOR-03, CATEGOR-04 | Phase 3 | 3 |
| Analytics | ANALYTICS-01 through ANALYTICS-04 | Phase 2 | 4 |
| AI Recommendations | AI-01 through AI-05 | Phase 3 | 5 |
| UX Redesign | UX-01 through UX-04 | Phase 1 | 4 |
| Lightweight Rewards | REWARD-01 through REWARD-03 | Phase 4 | 3 |
| **Total** | | | **39** |

**✓ 39/39 v1 requirements mapped — No orphans**

---

## Phase Dependency Chain

```
Phase 1 (Foundation) → Phase 2 (Analytics) → Phase 3 (AI & Haptics) → Phase 4 (Polish)
```

- Phase 1 must come first: configures thresholds, permissions, and preferences that everything downstream depends on
- Phase 2 needs configured thresholds + accumulated data to generate meaningful charts
- Phase 3 needs analytics data + user preferences to deliver context-rich AI recommendations
- Phase 4 needs to understand user behavior patterns to know what to celebrate

---

## Research Flags

| Phase | Research Needed | Why |
|-------|----------------|-----|
| Phase 1 | Skip | Standard HorizontalPager + DataStore pattern, well-documented |
| Phase 2 | Skip | Vico migration is version bump + import rename; WorkManager is standard |
| Phase 3 | **Needs research** | Gemini prompt engineering with user data, confidence scoring, local heuristic fallback |
| Phase 4 | Light research | Lottie integration is standard; reward animation design needs iteration |

---

*Roadmap derived from 39 v1 requirements across 9 categories. Coarse granularity (4 phases).*
*Last updated: 2026-03-29*

---

# v2.0 Roadmap: Posture Monitoring

**Created:** 2026-04-03
**Granularity:** Coarse (4 phases)
**Coverage:** 19/19 v2 requirements mapped ✓

---

## Phases

- [x] **Phase 5: Detection Engine** — ML Kit Face Detection + IMU fusion + merged analyzer + smart retry + posture toggle (completed 2026-04-03)
- [x] **Phase 6: Calibration & UX** — Calibration flow, posture status indicator, settings screen, bubble overlay extension, onboarding integration (3/4 plans) (completed 2026-04-03)
- [x] **Phase 7: Alerts & Interventions** — Sustained slouch alerts, haptic nudges, exercise suggestions, weekly AI posture report (completed 2026-04-04)
- [ ] **Phase 8: Analytics & Insights** — Daily posture score, trend charts, AI insights, Insights page integration

---

## Phase Details

### Phase 5: Detection Engine

**Goal**: The app reliably detects head posture through sensor fusion — camera-based Euler angles as primary signal, IMU tilt as fallback — with a merged camera pipeline and graceful handling when no face is detected.

**Depends on**: Phase 4 (existing codebase foundation)

**Requirements**: DET-01, DET-02, DET-03, DET-04, DET-05, INT-01

**Success Criteria** (what must be TRUE):
  1. User can enable posture monitoring via a toggle in existing tracking controls (DataStore preference)
  2. App captures head Euler angles (X, Y, Z) during 15-second sampling windows using ML Kit Face Detection with LANDMARK_MODE_ALL
  3. IMU Rotation Vector sensor provides device tilt readings at ~5Hz (SENSOR_DELAY_NORMAL) during sampling windows
  4. Sensor fusion produces a single posture reading per window — camera primary, IMU fallback, cross-validation reduces false positives
  5. When no face is detected, the system waits and retries instead of reporting invalid posture or 0 BPM
  6. Both Face Detection and Face Mesh run on the same CameraX stream without conflicts or crashes

**Plans**: TBD

**UI hint**: yes

---

### Phase 6: Calibration & UX

**Goal**: Users calibrate their personal baseline on first enable, see real-time posture status (Good/Fair/Poor) in the bubble overlay, and can configure all posture settings — with the feature explained during onboarding.

**Depends on**: Phase 5

**Requirements**: CAL-01, CAL-02, CAL-03, OVERLAY-P01, INT-02

**Success Criteria** (what must be TRUE):
  1. User completes a calibration flow on first enable — holds phone at normal viewing angle for 5 seconds to capture baseline Euler X
  2. User sees posture status indicator (Good/Fair/Poor) updating in real-time based on fused tilt angle relative to their calibration baseline
  3. User can access a posture settings screen with toggle, threshold slider, quiet hours picker, and re-calibration button
  4. Bubble overlay displays posture status icon with color coding alongside existing screen time and eye health indicators
  5. New users see posture feature explained during onboarding flow with clear value proposition

**Plans**: TBD

**UI hint**: yes

---

### Phase 7: Alerts & Interventions

**Goal**: The app proactively intervenes when it detects sustained poor posture — alerting the user with notifications, haptic nudges, targeted exercise suggestions, and a weekly AI-generated posture digest.

**Depends on**: Phase 6

**Requirements**: ALERT-01, ALERT-02, ALERT-03, ALERT-04

**Success Criteria** (what must be TRUE):
  1. User receives a notification after sustained poor posture exceeds configurable threshold (default 10 minutes), respecting quiet hours
  2. User feels a distinct haptic vibration pattern for posture correction — different from screen time nudges
  3. User sees posture-triggered exercise suggestions (e.g., "20 min slouching → try neck stretch") with a link to the existing exercise library
  4. User receives a weekly AI posture report via push notification with a natural language summary generated by Gemini

**Plans**: 3 plans

Plans:
- [x] 07-01-PLAN.md — Sustained slouch alerts + haptic nudges (notification pipeline, distinct vibration pattern, configurable threshold)
- [x] 07-02-PLAN.md — Posture-triggered exercise suggestions (deep link notifications, inline bubble suggestion)
- [x] 07-03-PLAN.md — Weekly AI posture report (WorkManager worker, Gemini summary, settings toggle)

**UI hint**: yes

---

### Phase 8: Analytics & Insights

**Goal**: Users can review their posture health over time through a daily score, trend charts, and AI-generated insights — all integrated into the existing Insights page.

**Depends on**: Phase 7

**Requirements**: ANAL-01, ANAL-02, ANAL-03, INT-03

**Success Criteria** (what must be TRUE):
  1. User sees a daily posture score (0-100) computed from % time in good posture + average tilt severity
  2. User views a posture trend chart (Vico line chart) with 7/30/90-day history on the Insights page
  3. User reads AI-generated natural language posture insights (e.g., "Your posture improved 15% this week")
  4. Posture section appears on the Insights page alongside existing screen time and eye health sections

**Plans**: TBD

**UI hint**: yes

---

## Progress Table

| Phase | Plans Complete | Status | Completed |
|-------|----------------|--------|-----------|
| 5. Detection Engine | 3/3 | Complete   | 2026-04-03 |
| 6. Calibration & UX | 4/4 | Complete   | 2026-04-03 |
| 7. Alerts & Interventions | 3/3 | Complete   | 2026-04-04 |
| 8. Analytics & Insights | 0/0 | Not started | - |

---

## Coverage Validation

| Category | Requirements | Phase | Count |
|----------|-------------|-------|-------|
| Detection Engine | DET-01, DET-02, DET-03, DET-04, DET-05 | Phase 5 | 5 |
| Calibration & UX | CAL-01, CAL-02, CAL-03 | Phase 6 | 3 |
| Alerts & Interventions | ALERT-01, ALERT-02, ALERT-03, ALERT-04 | Phase 7 | 4 |
| Analytics & Insights | ANAL-01, ANAL-02, ANAL-03 | Phase 8 | 3 |
| Overlay Extension | OVERLAY-P01 | Phase 6 | 1 |
| Integration | INT-01 | Phase 5 | 1 |
| Integration | INT-02 | Phase 6 | 1 |
| Integration | INT-03 | Phase 8 | 1 |
| **Total** | | | **19** |

**✓ 19/19 v2 requirements mapped — No orphans**

---

## Phase Dependency Chain

```
Phase 5 (Detection Engine) → Phase 6 (Calibration & UX) → Phase 7 (Alerts & Interventions) → Phase 8 (Analytics & Insights)
```

- Phase 5 must come first: sensor fusion pipeline is the foundation — nothing else works without reliable posture detection
- Phase 6 needs detection producing raw readings so calibration can capture a meaningful baseline and users can see status
- Phase 7 needs calibrated posture status to determine when sustained slouching occurs and trigger appropriate interventions
- Phase 8 needs the full data pipeline (detection → calibration → scoring) to compute daily scores and generate trend charts

---

## Research Flags

| Phase | Research Needed | Why |
|-------|----------------|-----|
| Phase 5 | **Needs research** | ML Kit Face Detection config for Euler angles, portrait mode coordinate transformation, MlKitAnalyzer vs sequential sampling, camera contention with blink detection |
| Phase 6 | Light research | Calibration UX patterns (Upright GO reference), threshold defaults research-backed |
| Phase 7 | **Needs research** | Gemini prompt engineering for weekly posture report, exercise mapping logic |
| Phase 8 | Light research | Posture scoring formula (Borg CR-10 adaptation), Vico chart styling for posture data |

---

# v3.0 Roadmap: Neo-Minimalist UI Redesign

**Created:** 2026-04-04
**Granularity:** Coarse (6 phases)
**Coverage:** 34/34 v3.0 requirements mapped ✓

---

## Phases

- [ ] **Phase 9: Theme Foundation** — Custom Chocolate Plum color scheme, disable dynamic colors, Vico restyling, category colors, full audit
- [ ] **Phase 10: Shared Components** — BentoGrid, BentoCard, StatCard, ChartComponents, EmptyStateCard, QuickLinkCard, grain texture
- [ ] **Phase 11: Navigation Restructure** — 5-tab bottom bar, persistent ChatFab, ModalBottomSheet chatbot, exercises sub-route
- [ ] **Phase 12: Screen Redesigns** — Home, Screen Time, Eye Health, Posture, Profile — all bento grid, all scrollable
- [ ] **Phase 13: Bubble Overlay Redesign** — New palette, categorized indicators, expand/collapse, haptics, preserve existing functionality
- [ ] **Phase 14: Illustrations & Polish** — Onboarding/auth/empty state illustrations, contrast validation, onboarding & auth redesign

---

## Phase Details

### Phase 9: Theme Foundation

**Goal**: The entire app renders with the new Neo-Minimalist color system — Chocolate Plum background, Muted Teal inactive cards, Lavender Veil active cards, Dodger Blue focus elements, Lime Cream peak interactions — with no dynamic color overrides and no hardcoded color literals remaining.

**Depends on**: Phase 8 (existing codebase foundation)

**Requirements**: THEME-01, THEME-02, THEME-03, THEME-04, THEME-05

**Success Criteria** (what must be TRUE):
  1. App displays Chocolate Plum (#554348) as the background across all screens — no sage-green or warm-gray tones remain
  2. Android 12+ devices do NOT override the palette with dynamic colors — the deliberate Chocolate Plum/Muted Teal/Lavender Veil scheme is preserved
  3. Vico charts render with the new palette — bars and lines use Dodger Blue and Lime Cream, text uses Lavender Veil, background is Chocolate Plum
  4. Category-colored elements use the updated semantic colors — DistractionRed (#E85D5D) for distractions, DodgerBlue for productivity, MutedTeal for utility
  5. No hardcoded color literals (e.g., `Color(0xFF...)`) remain in composable files — all colors flow through `MaterialTheme.colorScheme`

**Plans**: TBD

**UI hint**: yes

---

### Phase 10: Shared Components

**Goal**: A reusable bento grid component system exists — 2-column grid with 24dp rounded corners, themed cards (inactive = Muted Teal, active = Lavender Veil), stat cards, chart wrappers, empty states, quick links, and charcoal-grain texture overlay — all previewable independently in Android Studio.

**Depends on**: Phase 9

**Requirements**: BENTO-01, BENTO-02, BENTO-03, BENTO-04, BENTO-05, BENTO-06, BENTO-07

**Success Criteria** (what must be TRUE):
  1. User sees a 2-column bento grid layout with 12dp spacing and vertically scrollable root on any screen that uses it
  2. Cards display with 24dp rounded corners, solid Muted Teal (inactive) or Lavender Veil (active) backgrounds — no gradients or translucency
  3. Stat cards show a large metric number, label, and optional trend indicator in a single card
  4. Empty states display an illustration placeholder, title, and guidance text when no tracking data exists
  5. Quick link cards show an icon + label and navigate to the correct destination when tapped
  6. A subtle charcoal-grain texture is visible across the app surface at ~8% alpha — adds warmth without visual noise

**Plans**: 3 plans

Plans:
- [ ] 10-01-PLAN.md — BentoGrid + BentoCard: 2-column scrollable grid layout + themed card container (24dp corners, active/inactive states)
- [ ] 10-02-PLAN.md — StatCard + EmptyStateCard + QuickLinkCard: metric display, empty state guidance, navigation shortcuts
- [ ] 10-03-PLAN.md — ChartComponents + GrainTexture: Vico chart wrappers with new palette + charcoal-grain texture overlay

**UI hint**: yes

---

### Phase 11: Navigation Restructure

**Goal**: The app's navigation structure changes from 5 tabs (Home, Chatbot, Insights, Exercises, Profile) to a new 5-tab layout (Home, Screen Time, Eye Health, Posture, Profile) with a persistent Lime Cream ChatFab at bottom-right that opens the chatbot as a ModalBottomSheet, and exercises accessible via sub-route from quick links.

**Depends on**: Phase 10

**Requirements**: NAV-01, NAV-02, NAV-03, NAV-04, NAV-05

**Success Criteria** (what must be TRUE):
  1. Bottom navigation bar displays exactly 5 tabs: Home, Screen Time, Eye Health, Posture, Profile — each with correct icon and label
  2. Chatbot, Insights, and Exercises are no longer tab destinations in the bottom bar
  3. A solid Lime Cream FAB is visible at bottom-right on all 5 tabs — tapping it opens the chatbot
  4. Chatbot opens as a ModalBottomSheet overlay — dismissing it returns the user to the same tab they were on
  5. User can navigate to the Exercises screen via quick links from Home or feature pages — exercises are not in the bottom bar

**Plans**: 3 plans

Plans:
- [ ] 11-01-PLAN.md — Screen sealed class update + placeholder screens + MainActivity nav structure (NAV-01, NAV-02)
- [ ] 11-02-PLAN.md — ChatFab + ModalBottomSheet chatbot replacing Chatbot tab (NAV-03, NAV-04)
- [ ] 11-03-PLAN.md — Exercises sub-route via quick links (NAV-05)

**UI hint**: yes

---

### Phase 12: Screen Redesigns

**Goal**: All five main screens (Home, Screen Time, Eye Health, Posture, Profile) are rebuilt as bento grid layouts with the new theme, each displaying relevant stats, charts, settings, and exercise recommendations — and all screens scroll vertically when content exceeds the viewport.

**Depends on**: Phase 11

**Requirements**: SCRN-01, SCRN-02, SCRN-03, SCRN-04, SCRN-05, SCRN-06

**Success Criteria** (what must be TRUE):
  1. Home screen shows a personalized greeting with illustration, quick links to feature pages, and key stats overview (today's screen time, blink rate, posture status) in a bento grid
  2. Screen Time page displays today's total, distraction/productivity breakdown, screen time bar chart, 7-day avg comparison, top distraction app, recommended exercises, and settings (threshold, quiet hours, tracking toggle)
  3. Eye Health page displays current blink rate with confidence badge, total blinks, eye health status, blink rate line chart, 7-day avg comparison, 20-20-20 break timer, recommended eye exercises, and settings
  4. Posture page displays current posture status (Good/Fair/Poor), posture score (0-100), today's slouch count, posture trend chart, calibration status, quick calibration button, recommended exercises, and link to posture settings
  5. Profile page shows only user management (display name, email, sign out) and system-wide settings — feature-specific toggles have been moved to their dedicated pages
  6. All five screens scroll vertically on small devices — no content is clipped or inaccessible

**Plans**: TBD

**UI hint**: yes

---

### Phase 13: Bubble Overlay Redesign

**Goal**: The persistent bubble overlay is redesigned with the new Neo-Minimalist color palette, categorized indicators for screen time/eye health/posture, smooth expand/collapse sections with haptic feedback, and all existing functionality preserved (snooze, auto-minimize, drag-to-reposition, real-time state).

**Depends on**: Phase 9

**Requirements**: OVERLAY-V3-01, OVERLAY-V3-02, OVERLAY-V3-03, OVERLAY-V3-04, OVERLAY-V3-05

**Success Criteria** (what must be TRUE):
  1. Bubble overlay renders with the new color palette — no old green/neutral colors are visible anywhere in the overlay
  2. Indicators are organized into three distinct sections: screen time counter, eye health status, and posture status — each with its own visual treatment
  3. User can tap the bubble to expand and see all three categories with detail — tapping again collapses it to a minimal status indicator
  4. User feels haptic feedback when expanding or collapsing the bubble
  5. Existing functionality works unchanged — user can snooze the overlay, it auto-minimizes during fullscreen apps, drag-to-reposition works, and real-time intervention state updates correctly

**Plans**: 2 plans

Plans:
- [ ] 13-01-PLAN.md — Collapsed bubble rewrite (Cerulean bg, 12-image Greek philosopher mascot, no status dots) + expanded card rewrite (3 categorized sections with colored headers, smooth animation)
- [ ] 13-02-PLAN.md — Haptic feedback on expand/collapse (VibrationEffect.createOneShot 50ms) wired via callback from MindfulBubble to OverlayService

---

### Phase 14: Illustrations & Polish

**Goal**: Hand-drawn charcoal-grain style illustrations appear throughout the app — onboarding screens, auth screens, empty states, and the home greeting — all rendering correctly on the Chocolate Plum background, and the onboarding/auth flows are visually redesigned with the new palette and bento-style cards.

**Depends on**: Phase 10, Phase 12

**Requirements**: ILLUS-01, ILLUS-02, ILLUS-03, ILLUS-04, ILLUS-05, ILLUS-06

**Success Criteria** (what must be TRUE):
  1. Each of the 4 onboarding screens displays a unique hand-drawn charcoal-grain style illustration
  2. Login and register screens display illustrations appropriate to their state
  3. Screen Time, Eye Health, and Posture pages show illustrated empty states when no tracking data exists
  4. All illustrations render with sufficient contrast on the Chocolate Plum (#554348) background — line art uses light tones that are clearly readable
  5. Onboarding flow uses the new palette with bento-style cards and integrated illustrations — visually distinct from the old design
  6. Auth screens use the new palette with integrated illustrations — visually distinct from the old design

**Plans**: TBD

**UI hint**: yes

---

## Progress Table

| Phase | Plans Complete | Status | Completed |
|-------|----------------|--------|-----------|
| 9. Theme Foundation | 0/0 | Not started | - |
| 10. Shared Components | 0/0 | Not started | - |
| 11. Navigation Restructure | 0/0 | Not started | - |
| 12. Screen Redesigns | 0/0 | Not started | - |
| 13. Bubble Overlay Redesign | 0/0 | Not started | - |
| 14. Illustrations & Polish | 0/0 | Not started | - |

---

## Coverage Validation

| Category | Requirements | Phase | Count |
|----------|-------------|-------|-------|
| Color System & Theme | THEME-01 through THEME-05 | Phase 9 | 5 |
| Bento Grid Components | BENTO-01 through BENTO-07 | Phase 10 | 7 |
| Navigation Restructure | NAV-01 through NAV-05 | Phase 11 | 5 |
| Screen Redesigns | SCRN-01 through SCRN-06 | Phase 12 | 6 |
| Bubble Overlay Redesign | OVERLAY-V3-01 through OVERLAY-V3-05 | Phase 13 | 5 |
| Illustrations & Onboarding/Auth | ILLUS-01 through ILLUS-06 | Phase 14 | 6 |
| **Total** | | | **34** |

**✓ 34/34 v3.0 requirements mapped — No orphans**

---

## Phase Dependency Chain

```
Phase 9 (Theme Foundation) → Phase 10 (Shared Components) → Phase 11 (Navigation Restructure) → Phase 12 (Screen Redesigns)
                                                                 ↘
                                                                   Phase 13 (Bubble Overlay Redesign)
                                                                     
Phase 10 + Phase 12 → Phase 14 (Illustrations & Polish)
```

- **Phase 9** must come first — every visual element depends on the color palette
- **Phase 10** depends on Phase 9 — bento components use the new theme colors
- **Phase 11** depends on Phase 10 — navigation structure uses shared components (FAB, bottom bar styling)
- **Phase 12** depends on Phase 11 — screens need the new navigation destinations and bento grid components
- **Phase 13** depends only on Phase 9 — overlay is isolated, can proceed in parallel with Phase 11/12
- **Phase 14** depends on Phase 10 (illustration placeholders in components) and Phase 12 (screens exist to place illustrations in) — can proceed in parallel with Phase 13 once screens have placeholder slots

---

## Research Flags

| Phase | Research Needed | Why |
|-------|----------------|-----|
| Phase 9 | Skip | Standard M3 ColorScheme override — well-documented pattern |
| Phase 10 | Skip | Compose LazyVerticalGrid + ImageShader — standard primitives |
| Phase 11 | Skip | Scaffold FAB + ModalBottomSheet — standard Compose patterns |
| Phase 12 | Skip | Screen decomposition follows existing ViewModel patterns |
| Phase 13 | Light research | Expand/collapse animation patterns in OverlayService ComposeView |
| Phase 14 | **Needs research** | Hand-drawn illustration asset creation pipeline, Lottie JSON export workflow, charcoal-grain texture generation |
