# Project Research Summary

**Project:** MindfulFlow
**Domain:** Android digital wellbeing app
**Researched:** 2026-03-29
**Confidence:** HIGH

## Executive Summary

MindfulFlow is a brownfield Android digital wellbeing app that differentiates itself through a unique combination no competitor offers: physical eye health monitoring (blink rate via CameraX + ML Kit) paired with AI-powered behavioral coaching (Gemini 2.5 Flash) delivered through a persistent bubble overlay. The app already has a solid foundation — screen time tracking, app categorization, blink detection, an AI chatbot, exercise videos, and Firebase auth — but needs UX polish, onboarding, analytics charts, and tighter integration of its existing features to ship a credible v1.

Research identifies the app's core positioning as "awareness-first" — it doesn't block apps like Freedom or gamify usage like Forest. Instead, it builds lasting behavior change through timely, contextual nudges enhanced by haptic feedback and AI recommendations grounded in the user's actual data. The recommended stack adds six focused libraries (Vico 3.0.3 for charts, Lottie for reward animations, WorkManager for background aggregation, Hilt for dependency injection, kotlinx-datetime for time handling, and AndroidX Haptics built-in) — all compatible with the existing Kotlin 2.0.21 + Compose BOM 2025.07.00 + Firebase BOM 33.8.0 stack.

The biggest risks are onboarding drop-off (Android's aggressive permission requirements), notification fatigue (ironic for a wellbeing app), and AI recommendation quality (generic output erodes trust). All three are addressable through careful UX: progressive permission requests capped at 3-4 screens, notification caps with sensible defaults, and context-rich prompts that feed the user's actual screen time and blink data into Gemini.

## Key Findings

### Recommended Stack

**Core additions (beyond existing Kotlin/Compose/Firebase/CameraX/ML Kit/Gemini stack):**

- **Vico Compose 3.0.3** — Compose-native chart library for daily/weekly/monthly trend visualizations. Already in version catalog at outdated v1.15.0; upgrade is a version bump + import rename. v3 is actively maintained (3k stars, March 2026).
- **Lottie Compose 6.7.1** — Vector animations for lightweight reward feedback (animated checkmarks, breathing visualizations, progress celebrations). Airbnb-maintained, 35.6k stars. Tiny file sizes vs video.
- **AndroidX Haptics (built-in)** — No library needed. `LocalHapticFeedback` in Compose + `VibrationEffect` APIs at minSdk 26. Custom patterns via `VibrationEffect.Composition` on API 30+.
- **HorizontalPager (built-in)** — Already in Compose Foundation. Standard 2025-2026 approach for onboarding flows. No third-party library.
- **WorkManager 2.10.0** — Background daily aggregation of screen time and blink data into pre-computed trends. Doze-compatible, lifecycle-aware. Replaces fragile manual timer logic.
- **Hilt 2.54** — Dependency injection as ViewModels, repositories, and services multiply. Google's official recommendation. Can migrate incrementally from current manual DI.
- **kotlinx-datetime 0.6.2** — Kotlin-first date/time for analytics aggregations. Avoids java.time desugaring overhead.

**Critical:** Do NOT use Accompanist (deprecated — APIs now built into Compose), RxJava (paradigm mismatch with coroutines/StateFlow), or AppIntro (View-based, not Compose-native).

### Expected Features

**Must have (table stakes — P0):**
- Per-app screen time tracking (existing)
- App categorization with manual override (existing + AI enhancement)
- Onboarding flow with permission setup and threshold configuration
- Threshold-based screen time alerts with notifications
- Bubble overlay with real-time awareness (existing + enhancements)
- AI chatbot coaching (existing)
- Blink rate / eye health monitoring (existing)
- Basic insights screen with stats (existing + enhancements)
- Exercise video library (existing)

**Should have (competitive differentiators — P1):**
- Historical trend charts (daily/weekly/monthly) via Vico
- AI-first app categorization with Gemini + confidence scores
- Enhanced overlay with haptic nudges and time-remaining display
- Lightweight reward feedback (Lottie animations, not gamification)
- Focus mode sessions leveraging existing overlay infrastructure

**Defer (v2+):**
- Bedtime/sleep mode integration (Google DW already does this)
- Home screen widget (nice-to-have, not core)
- Wearable integration (requires companion app, major scope)
- Export/share wellbeing reports (wait for user demand)
- Scheduled focus session templates (Opal-style presets)

### Architecture Approach

**Major components (layered MVVM):**

1. **Presentation Layer** — Compose screens (Onboarding, Home, Analytics, Settings) consuming ViewModels via StateFlow
2. **ViewModel Layer** — OnboardingVM, AnalyticsVM, RecommendationVM managing UI state and user actions
3. **Service Layer** — ContextEngineService (tracking + blink detection) and OverlayService (bubble + haptics), communicating through InterventionManager singleton
4. **Repository Layer** — AppCategoryRepo and AnalyticsRepo abstracting DataStore (local) + Firestore (cloud) access
5. **Data Layer** — DataStore (fast local reads), Firestore (user profiles + sync), UsageStatsManager (system API)

**Key patterns:**
- **Onboarding via HorizontalPager** — conditional routing in MainActivity, DataStore flag to skip on return
- **Analytics via WorkManager** — daily aggregation worker pre-computes trends; ViewModels read cached data, never compute on-demand
- **AI recommendations with fallback** — Gemini for personalized suggestions, local heuristics for offline/degraded scenarios
- **Haptic overlay enhancements** — native VibrationEffect APIs, no third-party dependency

**New packages to add:** `onboarding/`, `analytics/`, `recommendations/`, `haptics/`

### Critical Pitfalls

1. **Onboarding drop-off** — Android permissions (UsageStats, Camera, Overlay) are aggressive and require system settings navigation. *Prevention:* Progressive permission requests, 3-4 screens max, show value before asking, allow skip-with-defaults.

2. **Notification fatigue** — A wellbeing app that nags users about their wellbeing is self-defeating. *Prevention:* Cap daily notifications (3-5 max), default to fewer with opt-in for more, use haptic nudges from overlay instead of push notifications.

3. **Screen time threshold tuning** — Hard-coded thresholds fail because users have wildly different baselines. *Prevention:* Research-backed defaults + user configuration during onboarding + presets (Strict/Moderate/Relaxed). Adaptive thresholds after first week of data.

4. **Overlay intrusiveness** — A bubble that blocks content becomes the thing users want to eliminate. *Prevention:* Default to minimal collapsed state, auto-minimize during video/fullscreen, drag-to-reposition (already exists), snooze option.

5. **AI recommendation quality** — Generic output ("use your phone less!") erodes trust faster than no AI at all. *Prevention:* Feed actual user data into prompts (screen time trends, blink patterns, exercise history), include time-of-day context, add thumbs up/down feedback, rate-limit recommendations.

## Implications for Roadmap

### Phase 1: Foundation & Onboarding (UX-First)
**Rationale:** PROJECT.md explicitly prioritizes "UX redesign and onboarding first." Research confirms onboarding drop-off is the #1 risk — users who don't complete setup see empty screens and uninstall. This phase must nail the first impression.
**Delivers:**
- Clean & minimal visual redesign (Headspace/Apple Health aesthetic)
- Onboarding flow (HorizontalPager, 3-4 screens, progressive permissions)
- Threshold configuration with presets (Strict/Moderate/Relaxed)
- App categorization review during setup
- Notification preference defaults (fewer is better)
- Privacy transparency during onboarding
**Addresses/Avoids:** Onboarding drop-off (Pitfall 6), notification fatigue (Pitfall 3), privacy trust (Pitfall 8), threshold tuning (Pitfall 1), overlay intrusiveness (Pitfall 4 — minimal default state)

### Phase 2: Analytics & Charts (Data Visibility)
**Rationale:** Users need proof that tracking works. Charts make data tangible. Requires Phase 1 thresholds to be configured (so alerts can generate historical data). Vico is already in the version catalog — wiring it is low-risk.
**Delivers:**
- Vico 3.0.3 integration (upgrade from v1.15.0, update imports)
- Daily/weekly/monthly screen time trend charts
- Blink rate trend visualization
- App usage breakdown charts
- WorkManager daily aggregation worker
- AnalyticsRepository with pre-computed trend reads
**Addresses/Avoids:** Computing analytics on-demand (anti-pattern), timezone handling issues

### Phase 3: AI Enhancement & Haptics (Intelligence Layer)
**Rationale:** AI recommendations need data from Phases 1-2 to be meaningful. Context-rich prompts require screen time trends and user-configured preferences. Haptics integrate with the enhanced overlay.
**Delivers:**
- AI-first app categorization with Gemini + confidence scores + manual override
- Enhanced bubble overlay (time remaining, eye health status, haptic nudges)
- Contextual AI recommendations based on actual user data
- HapticManager for vibration patterns across overlay and interventions
- Local heuristic fallback for offline AI scenarios
- Recommendation feedback mechanism (thumbs up/down)
**Addresses/Avoids:** AI recommendation quality (Pitfall 5), app categorization accuracy (Pitfall 7), blink detection confidence display (Pitfall 2)

### Phase 4: Polish & Rewards (Delight)
**Rationale:** Lightweight rewards and animations come last — they enhance engagement but aren't core value. Must understand user behavior patterns first to know what to encourage.
**Delivers:**
- Lottie reward animations (animated checkmarks, progress celebrations)
- Screen transitions and micro-interactions (Compose Animation)
- Focus mode sessions leveraging overlay
- Empty states and first-data-waiting UX
- Hilt migration (if DI complexity warrants it by this point)
- Final polish pass
**Addresses/Avoids:** Heavy gamification anti-feature, jargon in UI, offline states

### Phase Ordering Rationale

The phases follow a dependency chain: **Onboarding → Analytics → AI → Polish.** Onboarding must come first because it configures everything downstream (thresholds, permissions, preferences). Analytics come second because they need both configured thresholds and accumulated data. AI enhancement comes third because context-rich recommendations require analytics data and user preferences. Polish comes last because reward animations and micro-interactions need to know which behaviors to celebrate.

### Research Flags

| Phase | Research Needed | Why |
|-------|----------------|-----|
| Phase 1 (Onboarding) | **Skip** — standard HorizontalPager + DataStore pattern, well-documented | Pattern 1 in ARCHITECTURE.md is fully specified |
| Phase 2 (Analytics) | **Skip** — Vico migration is version bump + import rename; WorkManager pattern is standard | Pattern 2 in ARCHITECTURE.md is fully specified |
| Phase 3 (AI Enhancement) | **Needs research** — Prompt engineering for Gemini with user data context, confidence scoring for app categorization, local heuristic fallback design | Novel integration; no standard pattern exists for wellbeing-specific AI prompts |
| Phase 4 (Polish) | **Light research** — Lottie animation asset creation, focus mode session design | Lottie integration is standard; focus mode UX needs validation |

## Confidence Assessment

| Area | Confidence | Notes |
|------|------------|-------|
| Stack | HIGH | All technologies are Google-official or industry-standard (Vico 3k stars, Lottie 35.6k stars). Version compatibility verified. Sources include official Android docs and GitHub release pages. |
| Features | MEDIUM | Competitor analysis based on review articles and blogs (MEDIUM confidence sources). Feature prioritization is opinionated — user validation needed for anti-feature decisions. MVP definition aligns with PROJECT.md active requirements. |
| Architecture | HIGH | Patterns follow standard Android MVVM with Compose. All patterns (HorizontalPager, WorkManager aggregation, AI fallback) are well-documented. Anti-patterns are clearly identified with alternatives. |
| Pitfalls | HIGH | Pitfalls sourced from Android developer docs, competitor review analysis, and common digital wellbeing app failure modes. Phase-to-pitfall mapping is specific and actionable. |

## Gaps to Address

1. **Pricing model** — FEATURES.md competitor analysis shows price ranges ($0 to $99/yr) but MindfulFlow's pricing is "TBD." Needs decision before Phase 4 polish (affects feature scope).

2. **Gemini API cost modeling** — AI recommendations and categorization both hit Gemini API. No cost analysis exists for expected per-user API calls/day. Needed before Phase 3 to set rate limits and caching strategy.

3. **Adaptive threshold algorithm** — Pitfall 1 recommends adaptive thresholds based on first-week data, but no algorithm is specified. Needs design during Phase 1 or early Phase 2.

4. **Focus mode session design** — PROJECT.md lists focus sessions as a potential feature, but no UX research exists on session structure (timed? task-based? Pomodoro?). Needs validation before Phase 4.

5. **Hilt migration timing** — Stack recommends Hilt but architecture doesn't specify when manual DI becomes unmanageable. Decision point: if ViewModels exceed 6-7 by end of Phase 2, migrate in Phase 3; otherwise defer.

6. **Local-only mode scope** — Pitfall 8 recommends allowing local-only mode (no cloud sync) for privacy. Scope of this mode is undefined — does it disable AI features? Sync recommendations?

## Sources

### High Confidence (Official docs, release pages, project files)
- Android Developer Docs — HorizontalPager, WorkManager, VibrationEffect, UsageStatsManager, CameraX
- Vico GitHub releases (v3.0.3) and official migration guide
- Lottie Android GitHub releases (6.7.1)
- ML Kit Face Mesh documentation
- Firebase security best practices
- Gemini Nano official Android docs
- PROJECT.md and existing codebase analysis

### Medium Confidence (Community guides, review articles)
- Digital wellbeing competitor reviews (Intently, Opal, one sec, StayFree) — 2025-2026 articles
- Hilt dependency injection 2026 community guide
- WorkManager 2026 community guide
- Accompanist deprecation migration guide
- Google Digital Wellbeing stagnation report (9to5google, Feb 2026)
