# Requirements: MindfulFlow

**Defined:** 2026-03-29
**Core Value:** Help users build healthier phone habits through awareness, timely interventions, and personalized AI guidance.

## v1 Requirements

Requirements for initial release. Each maps to roadmap phases.

### Onboarding

- [ ] **ONBOARD-01**: User sees a 3-4 screen onboarding flow on first launch explaining the app's purpose
- [ ] **ONBOARD-02**: User configures screen time alert thresholds during onboarding (preset options: Strict/Moderate/Relaxed)
- [ ] **ONBOARD-03**: User grants required permissions progressively during onboarding (camera, usage stats, overlay) with clear explanations for each
- [ ] **ONBOARD-04**: User reviews and can override AI-generated app categorizations during onboarding
- [ ] **ONBOARD-05**: User can skip onboarding with sensible defaults applied

### Screen Time Tracking

- [ ] **TRACK-01**: User sees daily screen time per app on the home screen
- [ ] **TRACK-02**: User receives threshold-based alerts when exceeding time limits on distractive apps
- [ ] **TRACK-03**: User can adjust alert thresholds at any time from settings
- [ ] **TRACK-04**: Alerts respect quiet hours (configurable, default: sleep time)
- [ ] **TRACK-05**: Alert frequency is capped (max 3-5 nudges per day to prevent notification fatigue)

### Eye Health

- [ ] **EYE-01**: User sees blink rate status on the home screen and in the bubble overlay
- [ ] **EYE-02**: User receives eye break reminders when blink rate drops below healthy threshold
- [ ] **EYE-03**: Eye health data shows confidence levels (not shown when confidence is low)
- [ ] **EYE-04**: App degrades gracefully when camera permission is denied (manual eye break reminders instead)

### Bubble Overlay

- [ ] **OVERLAY-01**: User sees a minimal bubble overlay showing daily screen time counter and time remaining before alert
- [ ] **OVERLAY-02**: Overlay shows eye health status indicator
- [ ] **OVERLAY-03**: Overlay triggers haptic feedback when nudging user (VibrationEffect API)
- [ ] **OVERLAY-04**: User can drag-to-reposition the overlay bubble
- [ ] **OVERLAY-05**: User can snooze the overlay temporarily
- [ ] **OVERLAY-06**: Overlay auto-minimizes during fullscreen/video apps

### App Categorization

- [ ] **CATEGOR-01**: AI auto-categorizes installed apps as productive/distraction/utility
- [ ] **CATEGOR-02**: User can manually override any app's category
- [ ] **CATEGOR-03**: Low-confidence AI categorizations are flagged for user review
- [ ] **CATEGOR-04**: User overrides improve future categorization accuracy

### Analytics

- [ ] **ANALYTICS-01**: User views historical trend charts for screen time (daily/weekly/monthly)
- [ ] **ANALYTICS-02**: User views historical trend charts for blink rate
- [ ] **ANALYTICS-03**: Analytics data is pre-aggregated daily via WorkManager for fast screen loads
- [ ] **ANALYTICS-04**: User sees comparative insights ("You used 2hrs more today vs your 7-day average")

### AI Recommendations

- [ ] **AI-01**: User receives personalized recommendations based on their screen time, blink rate, and exercise data
- [ ] **AI-02**: AI suggests specific exercises from the exercises page based on user's current context
- [ ] **AI-03**: Recommendations degrade gracefully to local heuristics when Gemini API is unavailable
- [ ] **AI-04**: User can give thumbs up/down on recommendations to improve future suggestions
- [ ] **AI-05**: Recommendations are rate-limited (not every session)

### UX Redesign

- [ ] **UX-01**: App uses clean & minimal visual design (Headspace/Apple Health aesthetic)
- [ ] **UX-02**: All screens have proper empty states with helpful guidance
- [ ] **UX-03**: Privacy transparency is accessible during onboarding
- [ ] **UX-04**: Offline state is indicated and app uses cached data gracefully

### Lightweight Rewards

- [ ] **REWARD-01**: User receives visual encouragement (animated feedback) when staying within screen time limits
- [ ] **REWARD-02**: User sees streak indicator for consecutive days within limits
- [ ] **REWARD-03**: Rewards are lightweight (visual/animation only, no points/leaderboards)

## v2 Requirements

Deferred to future release. Tracked but not in current roadmap.

### Enhanced AI

- **AI-V2-01**: Adaptive thresholds that learn from user's first week of data
- **AI-V2-02**: Gemini Nano on-device fallback for devices that support it (Pixel 8+, Galaxy S24+)

### Focus Mode

- **FOCUS-01**: User can start a timed focus session that blocks distracting apps
- **FOCUS-02**: Focus session shows countdown and streak tracking

### Data Export

- **EXPORT-01**: User can export analytics data as CSV/PDF
- **EXPORT-02**: User can share weekly summary reports

### Breathing Exercises

- **BREATHE-01**: Guided breathing exercise integrated into eye break reminders

## Out of Scope

Explicitly excluded. Documented to prevent scope creep.

| Feature | Reason |
|---------|--------|
| Social/community features | Not aligned with focused personal wellbeing use case |
| Heavy gamification (points, achievements, leaderboards) | Contradicts clean & minimal aesthetic, keep feedback lightweight |
| iOS version | Android-first, iOS requires separate effort |
| Real-time chat between users | Single-user experience |
| Hard app blocking | Technically fragile on Android, philosophically misaligned with awareness approach |
| Accompanist library | All APIs absorbed into official Compose libraries already in use |

## Traceability

Which phases cover which requirements. Updated during roadmap creation.

| Requirement | Phase | Status |
|-------------|-------|--------|
| ONBOARD-01 | Phase 1 | Pending |
| ONBOARD-02 | Phase 1 | Pending |
| ONBOARD-03 | Phase 1 | Pending |
| ONBOARD-04 | Phase 1 | Pending |
| ONBOARD-05 | Phase 1 | Pending |
| TRACK-01 | Phase 1 | Pending |
| TRACK-02 | Phase 1 | Pending |
| TRACK-03 | Phase 1 | Pending |
| TRACK-04 | Phase 1 | Pending |
| TRACK-05 | Phase 1 | Pending |
| EYE-01 | Phase 1 | Pending |
| EYE-02 | Phase 1 | Pending |
| EYE-03 | Phase 2 | Pending |
| EYE-04 | Phase 1 | Pending |
| OVERLAY-01 | Phase 1 | Pending |
| OVERLAY-02 | Phase 1 | Pending |
| OVERLAY-03 | Phase 3 | Pending |
| OVERLAY-04 | Existing | Pending |
| OVERLAY-05 | Phase 1 | Pending |
| OVERLAY-06 | Phase 1 | Pending |
| CATEGOR-01 | Phase 3 | Pending |
| CATEGOR-02 | Phase 1 | Pending |
| CATEGOR-03 | Phase 3 | Pending |
| CATEGOR-04 | Phase 3 | Pending |
| ANALYTICS-01 | Phase 2 | Pending |
| ANALYTICS-02 | Phase 2 | Pending |
| ANALYTICS-03 | Phase 2 | Pending |
| ANALYTICS-04 | Phase 2 | Pending |
| AI-01 | Phase 3 | Pending |
| AI-02 | Phase 3 | Pending |
| AI-03 | Phase 3 | Pending |
| AI-04 | Phase 3 | Pending |
| AI-05 | Phase 3 | Pending |
| UX-01 | Phase 1 | Pending |
| UX-02 | Phase 1 | Pending |
| UX-03 | Phase 1 | Pending |
| UX-04 | Phase 1 | Pending |
| REWARD-01 | Phase 4 | Pending |
| REWARD-02 | Phase 4 | Pending |
| REWARD-03 | Phase 4 | Pending |

**Coverage:**
- v1 requirements: 39 total
- Mapped to phases: 39
- Unmapped: 0

---
*Requirements defined: 2026-03-29*
*Last updated: 2026-03-29 after initial definition*
