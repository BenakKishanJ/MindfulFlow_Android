# Requirements: MindfulFlow

**Defined:** 2026-03-29
**Core Value:** Help users build healthier phone habits through awareness, timely interventions, and personalized AI guidance.

## v1 Requirements

Requirements for initial release. Each maps to roadmap phases.

### Onboarding

- [x] **ONBOARD-01**: User sees a 3-4 screen onboarding flow on first launch explaining the app's purpose
- [x] **ONBOARD-02**: User configures screen time alert thresholds during onboarding (preset options: Strict/Moderate/Relaxed)
- [x] **ONBOARD-03**: User grants required permissions progressively during onboarding (camera, usage stats, overlay) with clear explanations for each
- [x] **ONBOARD-04**: User reviews and can override AI-generated app categorizations during onboarding
- [x] **ONBOARD-05**: User can skip onboarding with sensible defaults applied

### Screen Time Tracking

- [x] **TRACK-01**: User sees daily screen time per app on the home screen
- [x] **TRACK-02**: User receives threshold-based alerts when exceeding time limits on distractive apps
- [x] **TRACK-03**: User can adjust alert thresholds at any time from settings
- [x] **TRACK-04**: Alerts respect quiet hours (configurable, default: sleep time)
- [x] **TRACK-05**: Alert frequency is capped (max 3-5 nudges per day to prevent notification fatigue)

### Eye Health

- [x] **EYE-01**: User sees blink rate status on the home screen and in the bubble overlay
- [x] **EYE-02**: User receives eye break reminders when blink rate drops below healthy threshold
- [x] **EYE-03**: Eye health data shows confidence levels (not shown when confidence is low)
- [x] **EYE-04**: App degrades gracefully when camera permission is denied (manual eye break reminders instead)

### Bubble Overlay

- [x] **OVERLAY-01**: User sees a minimal bubble overlay showing daily screen time counter and time remaining before alert
- [x] **OVERLAY-02**: Overlay shows eye health status indicator
- [ ] **OVERLAY-03**: Overlay triggers haptic feedback when nudging user (VibrationEffect API)
- [ ] **OVERLAY-04**: User can drag-to-reposition the overlay bubble
- [x] **OVERLAY-05**: User can snooze the overlay temporarily
- [x] **OVERLAY-06**: Overlay auto-minimizes during fullscreen/video apps

### App Categorization

- [x] **CATEGOR-01**: AI auto-categorizes installed apps as productive/distraction/utility
- [x] **CATEGOR-02**: User can manually override any app's category
- [x] **CATEGOR-03**: Low-confidence AI categorizations are flagged for user review
- [x] **CATEGOR-04**: User overrides improve future categorization accuracy

### Analytics

- [x] **ANALYTICS-01**: User views historical trend charts for screen time (daily/weekly/monthly)
- [x] **ANALYTICS-02**: User views historical trend charts for blink rate
- [ ] **ANALYTICS-03**: Analytics data is pre-aggregated daily via WorkManager for fast screen loads
- [x] **ANALYTICS-04**: User sees comparative insights ("You used 2hrs more today vs your 7-day average")

### AI Recommendations

- [ ] **AI-01**: User receives personalized recommendations based on their screen time, blink rate, and exercise data
- [ ] **AI-02**: AI suggests specific exercises from the exercises page based on user's current context
- [ ] **AI-03**: Recommendations degrade gracefully to local heuristics when Gemini API is unavailable
- [x] **AI-04**: User can give thumbs up/down on recommendations to improve future suggestions
- [ ] **AI-05**: Recommendations are rate-limited (not every session)

### UX Redesign

- [x] **UX-01**: App uses clean & minimal visual design (Headspace/Apple Health aesthetic)
- [x] **UX-02**: All screens have proper empty states with helpful guidance
- [x] **UX-03**: Privacy transparency is accessible during onboarding
- [x] **UX-04**: Offline state is indicated and app uses cached data gracefully

### Lightweight Rewards

- [x] **REWARD-01**: User receives visual encouragement (animated feedback) when staying within screen time limits
- [x] **REWARD-02**: User sees streak indicator for consecutive days within limits
- [x] **REWARD-03**: Rewards are lightweight (visual/animation only, no points/leaderboards)

## v2 Requirements

Posture monitoring milestone — sensor fusion–based posture detection.

### Detection Engine

- [x] **DET-01**: ML Kit Face Detection integrated for head Euler angles (X, Y, Z) with correct config (LANDMARK_MODE_ALL)
- [x] **DET-02**: IMU Rotation Vector sensor listener for device tilt (TYPE_ROTATION_VECTOR, SENSOR_DELAY_NORMAL ~5Hz)
- [x] **DET-03**: Sensor fusion logic — camera primary, IMU fallback, cross-validation to reduce false positives
- [x] **DET-04**: Merged camera analyzer — Face Detection + Face Mesh run on same CameraX stream
- [x] **DET-05**: Smart retry when face not detected — wait and retry instead of reporting 0 BPM or invalid posture

### Calibration & UX

- [x] **CAL-01**: Calibration flow on first enable — "hold phone normally for 5 seconds" to capture baseline Euler X
- [x] **CAL-02**: Posture status indicator — Good/Fair/Poor based on fused tilt angle thresholds
- [x] **CAL-03**: Posture settings screen — toggle, threshold slider, quiet hours, calibration button

### Alerts & Interventions

- [x] **ALERT-01**: Sustained slouch alerts — notification after configurable time in poor posture (default 10 min), respects quiet hours
- [x] **ALERT-02**: Haptic posture nudges — distinct vibration pattern for posture correction via existing haptic system
- [x] **ALERT-03**: Posture-triggered exercise suggestions — "20 min slouching → try neck stretch" linking to existing exercise library
- [x] **ALERT-04**: Weekly AI posture report — WorkManager-triggered Gemini summary with push notification digest

### Analytics & Insights

- [ ] **ANAL-01**: Daily posture score (0-100) — weighted: % time good posture + average tilt severity
- [ ] **ANAL-02**: Posture trend chart — Vico line chart showing 7/30/90 day history
- [ ] **ANAL-03**: AI posture insights — Gemini natural language analysis ("Your posture improved 15% this week")

### Overlay Extension

- [x] **OVERLAY-P01**: Posture status in bubble — posture icon + color added to existing MindfulBubble

### Integration

- [x] **INT-01**: Posture toggle integrated with existing tracking controls (DataStore preference)
- [x] **INT-02**: Posture feature explained during onboarding flow
- [ ] **INT-03**: Posture section added to Insights page (alongside screen time and eye health)

## v3 Requirements (Deferred)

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

### Posture Enhancements

- **POSTURE-V2-01**: Forward head posture detection via interpupillary distance (IPD)
- **POSTURE-V2-02**: Posture + screen time correlation insights ("You slouch 40% more during distraction apps")
- **POSTURE-V2-03**: Hourly posture breakdown bar chart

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
| Continuous camera monitoring | Battery drain catastrophic (~15-25%/hour), use interval sampling instead |
| ML Kit Pose Detection (body pose) | Requires full torso visible — unrealistic for phone-held usage |
| Custom Kalman filter / sensor fusion library | TYPE_ROTATION_VECTOR already performs hardware-level fusion |
| Social/sharing posture data | Posture is deeply personal — keep all data private |
| Medical diagnosis claims | Wellbeing app, not medical device — regulatory nightmare |

## Traceability

### v1 Requirements

| Requirement | Phase | Status |
|-------------|-------|--------|
| ONBOARD-01 | Phase 1 | Complete |
| ONBOARD-02 | Phase 1 | Complete |
| ONBOARD-03 | Phase 1 | Complete |
| ONBOARD-04 | Phase 1 | Complete |
| ONBOARD-05 | Phase 1 | Complete |
| TRACK-01 | Phase 1 | Complete |
| TRACK-02 | Phase 1 | Complete |
| TRACK-03 | Phase 1 | Complete |
| TRACK-04 | Phase 1 | Complete |
| TRACK-05 | Phase 1 | Complete |
| EYE-01 | Phase 1 | Complete |
| EYE-02 | Phase 1 | Complete |
| EYE-03 | Phase 2 | Complete |
| EYE-04 | Phase 1 | Complete |
| OVERLAY-01 | Phase 1 | Complete |
| OVERLAY-02 | Phase 1 | Complete |
| OVERLAY-03 | Phase 3 | Pending |
| OVERLAY-04 | Phase 3 | Pending |
| OVERLAY-05 | Phase 1 | Complete |
| OVERLAY-06 | Phase 1 | Complete |
| CATEGOR-01 | Phase 3 | Complete |
| CATEGOR-02 | Phase 1 | Complete |
| CATEGOR-03 | Phase 3 | Complete |
| CATEGOR-04 | Phase 3 | Complete |
| ANALYTICS-01 | Phase 2 | Complete |
| ANALYTICS-02 | Phase 2 | Complete |
| ANALYTICS-03 | Phase 2 | Pending |
| ANALYTICS-04 | Phase 2 | Complete |
| AI-01 | Phase 3 | Pending |
| AI-02 | Phase 3 | Pending |
| AI-03 | Phase 3 | Pending |
| AI-04 | Phase 3 | Complete |
| AI-05 | Phase 3 | Pending |
| UX-01 | Phase 1 | Complete |
| UX-02 | Phase 1 | Complete |
| UX-03 | Phase 1 | Complete |
| UX-04 | Phase 1 | Complete |
| REWARD-01 | Phase 4 | Complete |
| REWARD-02 | Phase 4 | Complete |
| REWARD-03 | Phase 4 | Complete |

**Coverage:**
- v1 requirements: 39 total
- Mapped to phases: 39
- Unmapped: 0

### v2 Requirements

| Requirement | Phase | Status |
|-------------|-------|--------|
| DET-01 | Phase 5 | Complete |
| DET-02 | Phase 5 | Complete |
| DET-03 | Phase 5 | Complete |
| DET-04 | Phase 5 | Complete |
| DET-05 | Phase 5 | Complete |
| CAL-01 | Phase 6 | Complete |
| CAL-02 | Phase 6 | Complete |
| CAL-03 | Phase 6 | Complete |
| ALERT-01 | Phase 7 | Complete |
| ALERT-02 | Phase 7 | Complete |
| ALERT-03 | Phase 7 | Complete |
| ALERT-04 | Phase 7 | Complete |
| ANAL-01 | Phase 8 | Pending |
| ANAL-02 | Phase 8 | Pending |
| ANAL-03 | Phase 8 | Pending |
| OVERLAY-P01 | Phase 6 | Complete |
| INT-01 | Phase 5 | Complete |
| INT-02 | Phase 6 | Complete |
| INT-03 | Phase 8 | Pending |

**Coverage:**
- v2 requirements: 19 total
- Mapped to phases: 19
- Unmapped: 0

---
*Requirements defined: 2026-03-29*
*v2 requirements added: 2026-04-03*
*v2 roadmap created: 2026-04-03*
*Last updated: 2026-04-03 after v2.0 roadmap creation*
