# MindfulFlow

## What This Is

MindfulFlow is a digital wellbeing Android app that helps users reduce phone usage and build healthier habits. It tracks screen time with smart alerts, monitors eye health through blink rate analysis, detects poor posture via sensor fusion (camera + IMU), categorizes apps automatically, and provides AI-powered coaching through a persistent bubble overlay. The app uses Jetpack Compose, Firebase, and Google Generative AI (Gemini).

## Core Value

Help users build healthier phone habits through awareness, timely interventions, and personalized AI guidance.

## Requirements

### Validated

- ✓ Screen time tracking per app via `UsageStatsManager` — existing
- ✓ Blink rate analysis via CameraX + ML Kit Face Mesh — existing
- ✓ App categorization (productive/distraction/utility) with DataStore persistence — existing
- ✓ Bubble overlay showing real-time intervention state — existing
- ✓ AI chatbot powered by Gemini 2.5 Flash — existing
- ✓ Exercise videos with ExoPlayer playback — existing
- ✓ Firebase auth (email/password) and Firestore user profiles — existing
- ✓ Insights screen with screen time stats — existing
- ✓ Historical trend charts (bar chart for screen time, line chart for blink rate) — **Phase 2**
- ✓ Pre-aggregated daily data via WorkManager — **Phase 2**
- ✓ Comparative insight cards (today vs 7-day average) — **Phase 2**
- ✓ Eye health confidence badges with low-confidence gating — **Phase 2**
- ✓ 4-screen onboarding with progressive permissions — **Phase 1**
- ✓ Green/neutral visual redesign (Headspace/Apple Health) — **Phase 1**
- ✓ Threshold-based alerts with quiet hours and nudge cap — **Phase 1**
- ✓ Enhanced bubble overlay with snooze and haptic nudges — **Phase 1**

### Active

- [x] Onboarding-driven flow: clear setup on first launch, then the app guides the user through their day — **Phase 1 complete**
- [x] Clean & minimal visual redesign (Headspace/Apple Health aesthetic) — **Phase 1 complete**
- [x] AI-first app categorization: auto-categorize installed apps, user can override manually — **Phase 1 (local), Phase 3 (AI) complete**
- [x] Enhanced bubble overlay: daily screen time counter, time remaining before alert, eye health status, real-time nudges with haptic feedback — **Phase 1 + Phase 3 (waveform haptics) complete**
- [x] Threshold-based screen time alerts: notifications when user exceeds time limits on distractive apps (research optimal thresholds) — **Phase 1 complete**
- [x] Personalized AI recommendations based on user data, including exercise suggestions from the exercises page — **Phase 3 complete**
- [x] Historical trend analytics: daily/weekly/monthly charts for screen time, blink rate, app usage — **Phase 2 complete**
- [x] Lightweight reward feedback for corrective measures (visual encouragement, not heavy gamification) — **Phase 4 complete**

## Current Milestone: v3.0 Neo-Minimalist UI Redesign

**Goal:** Complete visual and structural overhaul — new solid-saturation color system, bento grid layouts, restructured navigation with dedicated feature pages, floating AI chatbot, and redesigned bubble overlay.

**Design system:**
- **Background**: Deep Chocolate Plum (#554348)
- **Inactive cards**: Muted Teal (#a5b452)
- **Active cards**: Lavender Veil (#e5e1ee)
- **Focus/Action**: Dodger Blue (#90bede)
- **Peak interaction**: Lime Cream (#c8d96f) — CTA, success, live indicator
- **Layout**: Bento Grid with 24dp rounded corners
- **Visuals**: Hand-drawn linear illustrations with charcoal-grain textures
- **Rules**: Zero gradients, zero translucency, high contrast typography
- **Feeling**: Professional, energetic, empathetic

**Navigation restructure (5 tabs + FAB):**
1. **Home** — User greeting, illustration, quick links, key stats overview
2. **Screen Time** — Dedicated page: stats, charts, settings, recommended exercises
3. **Eye Health** — Dedicated page: blink rate stats, charts, settings, recommended exercises
4. **Posture** — Dedicated page: posture score, charts, settings, recommended exercises
5. **Profile** — User management + system-wide settings only

**AI Chatbot**: Floating action button (bottom-right, solid Lime Cream) accessible from all pages

**All screens**: Scrollable (`verticalScroll`) when content exceeds viewport

**Bubble overlay redesign:**
- Updated to new color palette (no more old green/neutral)
- Proper categorization and layout of indicators (screen time, eye health, posture)
- Clean expand/collapse sections with clear visual hierarchy

**Illustrations**: Hand-drawn style for onboarding screens, auth screens, empty states, and encouragement moments

**Target features:**
- New Material 3 theme with custom color scheme (Chocolate Plum base)
- Bento grid layout components for all screens
- Restructured navigation: 5-tab bottom bar + floating chatbot FAB
- Redesigned Home screen with greeting, illustration, quick links, stats overview
- Dedicated Screen Time page (stats, charts, settings, exercise recommendations)
- Dedicated Eye Health page (blink rate stats, charts, settings, exercise recommendations)
- Dedicated Posture page (posture score, charts, settings, exercise recommendations)
- Redesigned Profile page (user management + system-wide settings only)
- Redesigned onboarding flow with illustrations
- Redesigned auth screens with illustrations
- Redesigned bubble overlay with categorized indicators and new palette
- All screens made scrollable for content overflow
- Vico charts restyled to new color palette
- Illustration assets for onboarding, auth, empty states

## Current Milestone: v2.0 Posture Monitoring

**Goal:** Add sensor fusion–based posture detection that distinguishes slouching from phone tilt, alerting users to bad posture and tracking posture health over time.

**Target features:**
- ML Kit Face Detection for head Euler angles (separate from existing Face Mesh)
- Rotation Vector sensor (IMU) for phone tilt — no new permission needed
- Sensor fusion: camera primary, IMU fallback, cross-validation
- Merged camera analyzer (Face Detection + Face Mesh on same stream)
- Smart retry when face not detected (no 0 BPM / invalid posture)
- Calibration flow on first enable ("hold phone normally for 5 seconds")
- Posture status indicator (Good/Fair/Poor) in bubble overlay
- Sustained slouch alerts with configurable threshold + quiet hours
- Haptic posture nudges with distinct vibration pattern
- Posture-triggered exercise suggestions from existing library
- Weekly AI posture report via Gemini + WorkManager
- Daily posture score (0-100) with trend charts on Insights page
- Posture settings screen (toggle, threshold, quiet hours, calibration)
- Posture feature explained during onboarding

**Deferred to post-v2.0:**
- Forward head posture via IPD (HIGH complexity, requires additional calibration)
- Posture + screen time correlation insights
- Hourly posture breakdown charts

### Out of Scope

- Social/community features — not aligned with focused personal wellbeing use case
- Heavy gamification (points, achievements, leaderboards) — keep feedback lightweight
- iOS version — Android-first, iOS later
- Real-time chat between users — single-user experience

## Context

- Brownfield project with existing codebase mapped (`.planning/codebase/`)
- MVVM architecture with Jetpack Compose, single-activity pattern
- Manual DI (no Hilt/Koin), StateFlow-based state management
- Two background services: `ContextEngineService` (tracking + blink detection) and `OverlayService` (bubble overlay)
- Vico 3.0.3 chart library wired into app dependencies (Phase 2)
- Firebase BOM 33.8.0, Gemini API via `BuildConfig.GEMINI_API_KEY`

## Constraints

- **Tech stack**: Kotlin + Jetpack Compose + Firebase — established, no framework changes
- **Scope**: Focused v3.0 — complete UI/UX redesign, all existing features preserved
- **Priority**: Detection engine first, then UX, then analytics, then interventions
- **Visual**: Neo-Minimalist Solid-Saturation — Chocolate Plum base, bento grids, hand-drawn illustrations, zero gradients/translucency
- **Battery**: Interval-based sampling only — continuous camera monitoring prohibited
- **Privacy**: Posture data stays local by default, cloud sync opt-in

## Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| UX redesign before analytics | Users won't engage with data if the experience is confusing | — Pending |
| Keep all existing features | They form the foundation; just need better integration | — Pending |
| AI-first app categorization with manual override | Reduces friction, user retains control | — Pending |
| Lightweight rewards only | Avoid gamification bloat, keep focus on awareness | — Pending |
| Onboarding-driven setup | Users need clear initial configuration for tracking thresholds | — Pending |
| Extend ContextEngineService for posture (no new service) | Avoids duplicate camera conflicts, multiple notifications, battery overhead | — Pending |
| Interval-based sampling for posture (15s windows) | Continuous camera = catastrophic battery drain | — Pending |
| Calibration mandatory for posture scoring | Without baseline, scores are meaningless and users distrust the feature | — Pending |

## Evolution

This document evolves at phase transitions and milestone boundaries.

**After each phase transition** (via `/gsd-transition`):
1. Requirements invalidated? → Move to Out of Scope with reason
2. Requirements validated? → Move to Validated with phase reference
3. New requirements emerged? → Add to Active
4. Decisions to log? → Add to Key Decisions
5. "What This Is" still accurate? → Update if drifted

**After each milestone** (via `/gsd-complete-milestone`):
1. Full review of all sections
2. Core Value check — still the right priority?
3. Audit Out of Scope — reasons still valid?
4. Update Context with current state

---
*Last updated: 2026-04-04 after v3.0 milestone start*
