# Feature Research

**Domain:** Android digital wellbeing app
**Researched:** 2026-03-29
**Confidence:** MEDIUM

## Executive Summary

The digital wellbeing app market has 5 distinct philosophical approaches: **gamification** (Forest), **blocking** (Freedom, Opal), **friction/intervention** (one sec, Intently), **tracking/analytics** (StayFree, Google Digital Wellbeing), and **awareness** (our space). MindfulFlow's unique position is the **only app combining physical health monitoring (blink rate) with behavioral screen time coaching via AI**. No competitor does both eye health tracking and AI-powered wellbeing coaching.

**Key insight from research:** Apps that block users have the fundamental problem of being easily bypassed. Apps that build awareness through timely, contextual nudges create longer-lasting behavior change. MindfulFlow's bubble overlay + AI coaching approach aligns with the awareness/intervention model, which has the best long-term retention according to reviews.

---

## Feature Landscape

### Table Stakes (Users Expect These)

Features present in 3+ major competitors. Missing these makes the app feel incomplete or untrustworthy.

| Feature | Why Expected | Complexity | Notes |
|---------|--------------|------------|-------|
| **Per-app screen time tracking** | Every competitor has this; Google Digital Wellbeing sets the baseline expectation | Low (already exists) | Use `UsageStatsManager` — existing implementation |
| **Daily/weekly/monthly usage breakdowns** | StayFree, Google DW, Opal all show time-period analytics | Medium (already exists partially) | Insights screen exists; needs monthly view and charts |
| **App time limits with alerts** | Google DW, StayFree, Opal, Freedom all offer this | Medium | Threshold alerts are in Active requirements |
| **App blocking/limiting** | StayFree, Freedom, Opal, Google DW all block apps | Medium | Differentiate by framing as "mindful pause" not hard block |
| **Notification when limit approached** | StayFree, Google DW, Refocus all notify | Low | Standard Android notification |
| **Focus mode** | Google DW, Opal, Freedom, Forest all have focus sessions | Medium | Could leverage existing bubble overlay |
| **App categorization** | Google DW auto-categorizes; StayFree groups by type | Low (already exists) | Existing: productive/distraction/utility with DataStore |
| **Onboarding flow** | All quality competitors have guided setup; Google DW and one sec emphasize this | Medium | Active requirement; critical for threshold configuration |
| **Privacy-respecting data model** | Intently's key differentiator is privacy; users increasingly expect it | Low | Keep data local-first; Firestore only for user profile |

### Differentiators (Competitive Advantage)

Features that set MindfulFlow apart. No or few competitors have these.

| Feature | Value Proposition | Complexity | Notes |
|---------|-------------------|------------|-------|
| **Blink rate / eye health monitoring** | **UNIQUE TO MINDFULFLOW.** No other wellbeing app tracks physical eye health. Combines screen time + physical health | Medium (already exists) | CameraX + ML Kit Face Mesh; existing implementation |
| **Persistent bubble overlay with real-time context** | Most apps are "set and forget." Our overlay provides live awareness — time remaining, eye health status, nudges | Medium (already exists, needs enhancement) | `OverlayService` + ComposeView; existing infrastructure |
| **AI coaching chatbot (Gemini)** | one sec asks "why are you opening this?"; we go further with contextual AI guidance based on your actual usage data | Medium (already exists) | Gemini 2.5 Flash; existing ChatViewModel |
| **AI-first app categorization** | Opal and Google DW auto-categorize, but don't use AI. AI categorization with manual override is smarter | Medium | Active requirement; needs Gemini integration for categorization |
| **Holistic health + screen time** | No competitor connects screen behavior to physical health outcomes. We do: blink rate → eye strain → recommendations | Low (data exists, needs UX) | OcularStatus already in InterventionManager |
| **Exercise video library with contextual suggestions** | Clearspace does physical exercise as friction (iOS-only). We suggest exercises based on your state — more holistic | Low (already exists) | ExoPlayer integration; existing ExercisesScreen |
| **Lightweight positive reinforcement** | Forest uses gamification (trees). We use gentle encouragement aligned with Headspace/Apple Health aesthetic | Medium | Active requirement; visual feedback, not points/achievements |

### Anti-Features (Commonly Requested, Often Problematic)

Features that should deliberately NOT be built.

| Feature | Why Requested | Why Problematic | Alternative |
|---------|---------------|-----------------|-------------|
| **Heavy gamification (points, achievements, leaderboards)** | Forest proves gamification works for some users | Conflicts with "clean & minimal" brand; novelty wears off in weeks (Forest reviews confirm this); creates extrinsic motivation that collapses when rewards stop | Lightweight visual encouragement: subtle progress indicators, gentle affirmations |
| **Social/community features** | Opal has leaderboards; Forest has social planting | Out of scope per PROJECT.md; dilutes personal wellbeing focus; privacy concerns; moderation overhead | N/A — explicitly out of scope |
| **Hard app blocking (cannot be bypassed)** | Users request "make it impossible to cheat" | Technically impossible on Android without device admin (poor UX); Freedom/Opal reviews show users resent hard blocks; contradicts awareness-based philosophy | Mindful friction: breathing pause, contextual question, haptic nudge — user retains agency |
| **Parental controls** | Market segment wants it | Different product category (parental control vs personal wellbeing); adds complexity without serving core user | N/A — different market |
| **Cross-platform sync (iOS)** | Broader reach | Enormous scope increase; Android-first is a constraint in PROJECT.md; iOS version would require full rewrite | Focus on Android excellence first |
| **Real-time social accountability** | "Study with friends" features exist in Forest | Ongoing maintenance; moderation burden; conflicts with privacy-first approach | N/A — out of scope |

---

## Feature Dependencies

```
Onboarding Flow
├── App Categorization (AI-first) ← needs Gemini + installed app list
├── Threshold Configuration ← needs per-app tracking data
└── Permission Setup ← UsageStats, Camera, Overlay permissions

Screen Time Tracking (existing)
├── Per-app time accumulation
├── App Categorization (existing)
├── Threshold Alerts → Notification system
└── Insights/Analytics → Historical data storage → Charts (Vico)

Blink Rate Analysis (existing)
├── CameraX + ML Kit
├── Ocular Health Status
└── Exercise Recommendations ← Exercise library (existing)

Bubble Overlay (existing)
├── Real-time screen time counter
├── Time remaining before alert
├── Eye health status indicator
└── Haptic nudges

AI Chatbot (existing)
├── Gemini 2.5 Flash
├── User context (screen time data, blink rate)
└── Personalized recommendations

Historical Analytics
├── Screen time trends (daily/weekly/monthly)
├── Blink rate trends
├── App usage breakdowns
└── Vico chart library (declared but not wired)
```

### Dependency Notes

- **Onboarding → everything:** Onboarding must configure permissions and thresholds before tracking can begin. First impression shapes retention.
- **Tracking → Analytics:** Analytics require historical data; don't build charts until enough data exists (min 7 days for weekly, 30 days for monthly).
- **Categorization → AI:** AI categorization depends on Gemini API availability; need fallback to manual categorization if API fails.
- **Overlay → Tracking:** Overlay needs real-time data from ContextEngineService via InterventionManager.
- **Blink Analysis → Exercise Suggestions:** Exercise recommendations should be contextual to blink rate/eye health status.
- **Vico charts exist in version catalog but not in app dependencies** — need to wire into build.gradle before analytics phase.

---

## MVP Definition

### Launch With (v1)

Features that must be present for a credible launch.

| Feature | Why Essential |
|---------|---------------|
| Screen time tracking (existing) | Core product value; without it, there's no product |
| App categorization (existing + AI enhancement) | Users need apps grouped to make sense of data |
| Onboarding flow | Guides first-time setup; without it, users configure nothing and see empty screens |
| Threshold-based alerts | Primary intervention mechanism; the "so what?" of tracking data |
| Insights with basic charts | Proof that tracking is working; motivation to continue |
| Bubble overlay (existing + enhancements) | Real-time awareness is the core UX differentiator |
| AI chatbot (existing) | Coaching companion; differentiator vs pure tracking apps |
| Blink rate monitoring (existing) | The unique feature no competitor has; eye health awareness |
| Exercise videos (existing) | Complements blink rate; holistic health angle |

### Add After Validation (v1.x)

Features to add once v1 proves user engagement.

| Feature | Trigger for Adding |
|---------|-------------------|
| Historical trend charts (daily/weekly/monthly) | After 30+ days of data collection; Vico wiring needed |
| AI-first app categorization with Gemini | After basic manual categorization is stable |
| Enhanced overlay (time remaining, haptic nudges) | After basic overlay proves non-intrusive |
| Lightweight reward feedback | After understanding which behaviors users want encouraged |
| Export/share wellbeing report | When users ask "how do I show my doctor/boss/therapist my progress" |

### Future Consideration (v2+)

Features to defer.

| Feature | Why Defer |
|---------|-----------|
| Bedtime/sleep mode integration | Separate product concern; Google DW already does this |
| Widget for home screen | Nice-to-have; not core to wellbeing experience |
| Wearable integration (eye strain from smartwatch) | Requires companion app; significant scope |
| Scheduled focus sessions with templates | Opal's preset modes are nice but not essential |
| Weekly wellbeing digest email | Requires email infrastructure; not core |

---

## Feature Prioritization Matrix

| Feature | User Value | Implementation Cost | Priority |
|---------|-----------|---------------------|----------|
| Screen time tracking | HIGH | LOW (exists) | P0 |
| App categorization | HIGH | LOW (exists) | P0 |
| Onboarding flow | HIGH | MEDIUM | P0 |
| Threshold alerts | HIGH | MEDIUM | P0 |
| Bubble overlay | HIGH | MEDIUM (exists) | P0 |
| AI chatbot | HIGH | LOW (exists) | P0 |
| Blink rate monitoring | HIGH | LOW (exists) | P0 |
| Basic insights screen | HIGH | MEDIUM | P0 |
| Exercise library | MEDIUM | LOW (exists) | P0 |
| Historical charts (Vico) | MEDIUM | MEDIUM | P1 |
| AI app categorization | MEDIUM | MEDIUM | P1 |
| Enhanced overlay details | MEDIUM | MEDIUM | P1 |
| Lightweight rewards | MEDIUM | LOW | P1 |
| Focus mode sessions | MEDIUM | MEDIUM | P1 |
| Export wellbeing report | LOW | LOW | P2 |
| Home screen widget | LOW | MEDIUM | P2 |

---

## Competitor Feature Analysis

| Feature | Forest | Opal | one sec | Google DW | StayFree | MindfulFlow |
|---------|--------|------|---------|-----------|----------|-------------|
| Screen time tracking | ✗ | ✓ | Limited | ✓ | ✓ | ✓ |
| App blocking | ✗ | ✓ | ✓ | ✓ (weak) | ✓ | Mindful pause |
| Focus sessions | ✓ (timer) | ✓ | ✓ | ✓ | ✓ | Bubble overlay |
| Gamification | ✓ (trees) | ✓ (gems) | ✗ | ✗ | ✗ | ✗ (intentional) |
| Eye health tracking | ✗ | ✗ | ✗ | ✗ | ✗ | **✓ (unique)** |
| AI coaching | ✗ | ✗ | ✗ | ✗ | ✗ | **✓ (unique)** |
| Breathing exercises | ✗ | ✗ | ✓ | ✗ | ✗ | Planned |
| Analytics/charts | ✗ | ✓ | Basic | ✓ | ✓ | Planned |
| Privacy-first | Good | Good | Excellent | Poor | Fair | Local-first |
| Price | $3.99 / Free | $99/yr | $20/yr | Free | Free-$2/mo | TBD |
| Android | ✓ | ✗ | ✓ | ✓ | ✓ | ✓ |
| Onboarding | Minimal | Good | Setup-heavy | Auto | Minimal | Planned |

### Our Approach vs Competitors

**vs Forest:** Forest is gamification-first (grow trees). We're awareness-first (understand your body + habits). Different audience: Forest = students needing motivation; MindfulFlow = health-conscious users wanting holistic wellbeing.

**vs Opal:** Opal is blocking-first with beautiful design. We're nudging-first with health monitoring. Opal's $99/yr and Apple-only leave a gap for affordable Android users wanting premium experience.

**vs one sec:** one sec does one thing well (breathing pause). We include that concept (bubble overlay nudges) plus much more: eye health, AI coaching, exercise library. one sec is a feature; we're a platform.

**vs Google Digital Wellbeing:** Google DW is bare-bones tracking that's easy to ignore. We provide intelligent, contextual interventions that actually change behavior. Google DW is the baseline we exceed.

**vs StayFree:** StayFree is budget tracking + blocking. We're premium awareness + coaching. Different positioning entirely.

---

## Sources

- Intently comparison article: "Best Digital Wellbeing Apps 2026" (liveintently.app, Jan 2026) — MEDIUM confidence (competitor blog, but detailed feature analysis)
- Opal review (mindsightnow.com, Jul 2025) — MEDIUM confidence
- one sec review (bustle.com, Aug 2025) — MEDIUM confidence
- StayFree review (expertmistry.com, Jan 2026) — MEDIUM confidence
- Google Digital Wellbeing stagnation (9to5google.com, Feb 2026) — HIGH confidence (news source)
- one sec iOS integration (one-sec.app, Mar 2026) — HIGH confidence (official blog)
- Eye health apps on Play Store (EyeMate, Blinkz) — MEDIUM confidence (existing but niche)
- MindfulFlow PROJECT.md and ARCHITECTURE.md — HIGH confidence (project documents)

---

*Feature research for: Android digital wellbeing app*
*Researched: 2026-03-29*
