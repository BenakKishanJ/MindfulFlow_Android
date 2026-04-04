# Requirements: MindfulFlow v3.0

**Defined:** 2026-04-04
**Core Value:** Help users build healthier phone habits through awareness, timely interventions, and personalized AI guidance.

## v3.0 Requirements

### Color System & Theme

- [ ] **THEME-01**: Full Material 3 `darkColorScheme` override with Chocolate Plum (#554348) background, Dodger Blue (#90bede) primary, Lime Cream (#c8d96f) tertiary, Lavender Veil (#e5e1ee) on-surface, Muted Teal (#a5b452) surface variant
- [ ] **THEME-02**: Dynamic colors disabled (`dynamicColor = false`) to prevent Android 12+ from overriding the deliberate palette
- [ ] **THEME-03**: Vico charts restyled via `ProvideVicoTheme` with custom `VicoTheme` mapping to new palette
- [ ] **THEME-04**: Category semantic colors updated — DistractionRed (#E85D5D), ProductivityTint → DodgerBlue, UtilityTint → MutedTeal
- [ ] **THEME-05**: All existing `MaterialTheme.colorScheme.*` references audited — no hardcoded color literals remain in composables

### Bento Grid Components

- [ ] **BENTO-01**: Reusable `BentoGrid` composable with 2-column layout, 12dp spacing, and `verticalScroll` root
- [ ] **BENTO-02**: `BentoCard` composable with 24dp rounded corners (`RoundedCornerShape(24.dp)`), solid color backgrounds (inactive = MutedTeal, active = LavenderVeil), consistent internal padding
- [ ] **BENTO-03**: `StatCard` composable for displaying metric values (big number + label + optional trend indicator) in bento grid
- [ ] **BENTO-04**: Extracted `ChartComponents` — Vico chart wrappers restyled to new palette (bar charts for screen time, line charts for blink rate/posture)
- [ ] **BENTO-05**: `EmptyStateCard` composable with illustration placeholder, title, and guidance text for when no data exists
- [ ] **BENTO-06**: `QuickLinkCard` composable for navigation shortcuts (icon + label) on Home screen and feature pages
- [ ] **BENTO-07**: Charcoal-grain texture overlay component using 64x64 noise PNG with `ImageShader` + `BlendMode.Overlay` at ~8% alpha

### Navigation Restructure

- [ ] **NAV-01**: `Screen` sealed class updated — 5 tab destinations: Home, ScreenTime, EyeHealth, Posture, Profile (Chatbot, Insights, Exercises removed as tabs)
- [ ] **NAV-02**: Bottom navigation bar displays 5 `NavigationBarItem` with correct icons and labels
- [ ] **NAV-03**: Persistent `ChatFab` — solid Lime Cream FAB at bottom-right, accessible from all 5 tabs via `Scaffold.floatingActionButton`
- [ ] **NAV-04**: Chatbot opens as `ModalBottomSheet` overlay (not a navigation destination), preserving current tab context on dismiss
- [ ] **NAV-05**: Exercises accessible as sub-route via quick links from feature pages and Home screen (not in bottom bar)

### Screen Redesigns

- [ ] **SCRN-01**: Home screen redesigned as bento grid — user greeting with illustration, quick links to feature pages, key stats overview (today's screen time, blink rate, posture status)
- [ ] **SCRN-02**: Screen Time page — dedicated bento grid with today's total, distraction/productivity breakdown, screen time bar chart, 7-day avg comparison, top distraction app, recommended exercises, settings section (threshold, quiet hours, tracking toggle)
- [ ] **SCRN-03**: Eye Health page — dedicated bento grid with current blink rate + confidence badge, total blinks, eye health status, blink rate line chart, 7-day avg comparison, 20-20-20 break timer, recommended eye exercises, settings section (camera toggle, blink threshold)
- [ ] **SCRN-04**: Posture page — dedicated bento grid with current posture status (Good/Fair/Poor), posture score (0-100), today's slouch count, posture trend chart, calibration status, quick calibration button, recommended posture exercises, link to posture settings
- [ ] **SCRN-05**: Profile page simplified — user management (display name, email, sign out) + system-wide settings only (feature-specific toggles moved to dedicated pages)
- [ ] **SCRN-06**: All screens are vertically scrollable (`Modifier.verticalScroll` or `LazyColumn`) — content is never clipped on small devices

### Bubble Overlay Redesign

- [ ] **OVERLAY-V3-01**: Bubble overlay uses new color palette — no old green/neutral colors remain
- [ ] **OVERLAY-V3-02**: Indicators categorized into three sections: screen time counter, eye health status, posture status — each with distinct visual treatment
- [ ] **OVERLAY-V3-03**: Expand/collapse sections with smooth animation — collapsed shows minimal status, expanded shows all three categories with detail
- [ ] **OVERLAY-V3-04**: Haptic feedback on expand/collapse interactions
- [ ] **OVERLAY-V3-05**: Existing functionality preserved — snooze, auto-minimize during fullscreen, drag-to-reposition, real-time intervention state display

### Illustrations & Onboarding/Auth

- [ ] **ILLUS-01**: Hand-drawn charcoal-grain style illustration for each onboarding screen (4 illustrations minimum)
- [ ] **ILLUS-02**: Illustrations for auth screens (login and register states)
- [ ] **ILLUS-03**: Illustrated empty states for all feature pages (Screen Time, Eye Health, Posture) when no tracking data exists
- [ ] **ILLUS-04**: All illustrations render correctly on Chocolate Plum (#554348) background — line art in light tones for contrast
- [ ] **ILLUS-05**: Onboarding flow visually redesigned with new palette, bento-style cards, and illustration integration
- [ ] **ILLUS-06**: Auth screens visually redesigned with new palette and illustration integration

## v4 Requirements (Deferred)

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
- **POSTURE-V2-02**: Posture + screen time correlation insights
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
| Gradients or translucency in UI | Contradicts solid-saturation design system |
| Light theme variant | v3.0 is dark-only (Chocolate Plum base); light mode deferred |
| Custom runtime noise shaders | Use PNG overlays for v3.0; shaders add complexity for marginal gain |

## Traceability

| Requirement | Phase | Status |
|-------------|-------|--------|
| THEME-01 | Phase 9 | Pending |
| THEME-02 | Phase 9 | Pending |
| THEME-03 | Phase 9 | Pending |
| THEME-04 | Phase 9 | Pending |
| THEME-05 | Phase 9 | Pending |
| BENTO-01 | Phase 10 | Pending |
| BENTO-02 | Phase 10 | Pending |
| BENTO-03 | Phase 10 | Pending |
| BENTO-04 | Phase 10 | Pending |
| BENTO-05 | Phase 10 | Pending |
| BENTO-06 | Phase 10 | Pending |
| BENTO-07 | Phase 10 | Pending |
| NAV-01 | Phase 11 | Pending |
| NAV-02 | Phase 11 | Pending |
| NAV-03 | Phase 11 | Pending |
| NAV-04 | Phase 11 | Pending |
| NAV-05 | Phase 11 | Pending |
| SCRN-01 | Phase 12 | Pending |
| SCRN-02 | Phase 12 | Pending |
| SCRN-03 | Phase 12 | Pending |
| SCRN-04 | Phase 12 | Pending |
| SCRN-05 | Phase 12 | Pending |
| SCRN-06 | Phase 12 | Pending |
| OVERLAY-V3-01 | Phase 13 | Pending |
| OVERLAY-V3-02 | Phase 13 | Pending |
| OVERLAY-V3-03 | Phase 13 | Pending |
| OVERLAY-V3-04 | Phase 13 | Pending |
| OVERLAY-V3-05 | Phase 13 | Pending |
| ILLUS-01 | Phase 14 | Pending |
| ILLUS-02 | Phase 14 | Pending |
| ILLUS-03 | Phase 14 | Pending |
| ILLUS-04 | Phase 14 | Pending |
| ILLUS-05 | Phase 14 | Pending |
| ILLUS-06 | Phase 14 | Pending |

**Coverage:**
- v3.0 requirements: 34 total
- Mapped to phases: 34
- Unmapped: 0 ✓

---
*Requirements defined: 2026-04-04*
*Last updated: 2026-04-04 after v3.0 milestone requirements definition*
