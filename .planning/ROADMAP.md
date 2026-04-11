# Roadmap: Functional Completion

## Phase 1: Authentication
- [ ] Connect `AuthViewModel` to Firebase Auth (Login/Register).
- [ ] Implement `AuthState` handling in `AuthScreen`.

## Phase 2: ScreenTime
- [ ] Connect `ScreenTimeViewModel` to `UsageStatsManager`.
- [ ] Replace placeholder stats in `ScreenTimeScreen` with reactive data.

## Phase 3: Eye Health
- [ ] Connect `CameraX` and `BlinkAnalyzer` to `EyeHealthScreen`.
- [ ] Implement blink rate analytics.

## Phase 4: Posture
- [ ] Implement posture monitoring logic.
- [ ] Create posture feedback mechanism.

## Phase 5: Homepage
- [ ] Aggregate all service data into `HomeScreen` dashboard.
- [ ] Final UI polish and navigation flow verification.

## Phase 15: ScreenTime Data (Extended)
- [ ] App categorization UI with AI + manual edit
- [ ] Threshold display and modify
- [ ] AI insights card with refresh
- [ ] Charts and analytics

**Plans:** 6 plans
- [ ] 15-01-PLAN.md — ScreenTime Data Integration (existing)
- [ ] 15-02-PLAN.md — Wire real data to ScreenTimeScreen
- [ ] 15-03-PLAN.md — App categorization UI
- [ ] 15-04-PLAN.md — Threshold display & modify
- [ ] 15-05-PLAN.md — AI insights card
- [ ] 15-06-PLAN.md — Charts & analytics

## Phase 16: Eye Health (Extended)
- [ ] Real-time blink rate display
- [ ] Ocular health status
- [ ] Eye break reminders

**Plans:** 1 plan
- [ ] 16-01-PLAN.md — EyeHealthViewModel + real-time data wiring

## Phase 17: Posture (Extended)
- [x] [POSTURE-01] Live posture status display
- [x] [POSTURE-02] Real-time score and angle
- [x] [POSTURE-03] Posture history storage
- [x] [POSTURE-04] Slouch count tracking
- [x] [POSTURE-05] Trend charts
- [x] [POSTURE-06] Exercise deep links
- [x] [POSTURE-07] Settings navigation

**Plans:** 5 plans
- [x] 17-01-PLAN.md — Wire live posture data
- [x] 17-02-PLAN.md — Posture history storage
- [x] 17-03-PLAN.md — Load history for charts
- [x] 17-04-PLAN.md — Exercise deep links
- [x] 17-05-PLAN.md — Settings navigation

## Phase 18: Homepage Redesign
- [ ] V3.0 palette integration
- [ ] Bento layout with key metrics

## Phase 19: Bubble Integration
- [ ] Show screen time in bubble overlay
- [ ] Display threshold proximity
- [ ] Show distraction time
- [ ] Real-time updates during tracking

**Plans:** 1 plan
- [ ] 19-01-PLAN.md — Bubble Integration (data fields + UI restructure + rescan)

## Phase 20: Chatbot Enhancement
- [ ] Data provider functions for wellness context
- [ ] System prompt with personalization
- [ ] Typing indicator during API calls
- [ ] Conversation history persistence
- [ ] Dynamic suggestions based on user data

**Plans:** 1 plan
- [ ] 20-01-PLAN.md — Context-aware chatbot with persistence
