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
