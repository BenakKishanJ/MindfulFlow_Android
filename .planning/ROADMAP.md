# Roadmap: MindfulFlow

**Created:** 2026-03-29
**Granularity:** Coarse (4 phases)
**Coverage:** 39/39 v1 requirements mapped ✓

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
