# Feature Landscape

**Domain:** Digital Wellbeing Android App — v3.0 Neo-Minimalist UI Redesign
**Researched:** 2026-04-04

## Table Stakes

Features users expect from a modern wellbeing app. Missing = product feels incomplete or untrustworthy.

| Feature | Why Expected | Complexity | Notes |
|---------|--------------|------------|-------|
| **Personalized greeting on home** | Users expect the app to know them; "Good morning, [Name]" is baseline personalization in 2026 wellness apps | Low | Reuses existing `UserProfile` from Firestore; display name fallback for offline |
| **Today's screen time summary** | Core value proposition — users open the app to see this number first | Low | Already computed by `ScreenTimeViewModel`; needs bento card extraction |
| **App usage breakdown by category** | Users expect to see *what* they spent time on, not just total hours | Medium | Existing `AppCategoryRepository` provides data; needs new card layout with category color coding |
| **Daily/weekly/monthly time span toggle** | Standard pattern across all screen time apps (Google Digital Wellbeing, AppTime, etc.) | Low | Existing `TimeSpan` enum; needs restyled toggle in new palette |
| **Historical trend charts** | Users expect to see progress over time; absence signals "this app doesn't track" | Medium | Vico charts already wired; need full restyle to Chocolate Plum palette |
| **Settings per feature area** | Users expect granular control over tracking, alerts, quiet hours | Medium | Existing settings scattered; need consolidation into dedicated feature pages |
| **Quiet hours / notification control** | Wellness apps must respect user's sleep/focus time; absence feels hostile | Low | Already implemented; needs restyled settings card |
| **Onboarding with progressive permissions** | 70% of users abandon apps with overwhelming first-run experiences (Gapsy Studio 2026) | Medium | Already built; needs illustration integration and new visual style |
| **Auth screens (login/register)** | Non-negotiable for cloud-synced profiles | Low | Already built; needs illustration integration |
| **Scrollable screens** | Content overflow is inevitable; non-scrollable screens feel broken on small devices | Low | Simple `verticalScroll` wrapper on each screen |
| **Consistent bottom navigation** | 5-tab pattern is standard for multi-feature Android apps; users expect discoverability | Low | Navigation restructure from 4 to 5 tabs; `NavigationBar` + `NavigationBarItem` |
| **Empty states** | Before data exists, screens must guide not confuse | Low | New illustration assets needed; copy already exists in places |
| **Error states** | Network failures, permission denials, camera unavailable — all need graceful handling | Low | Existing `AuthState.Error` pattern; extend to all ViewModels |
| **Haptic feedback on interactions** | Expected in premium wellness apps; provides tactile confirmation without visual noise | Low | `HapticFeedback` API; add to card taps, toggle switches, FAB |

## Differentiators

Features that set MindfulFlow apart. Not expected, but highly valued when present.

| Feature | Value Proposition | Complexity | Notes |
|---------|-------------------|------------|-------|
| **Neo-Minimalist "Solid-Saturation" color system** | Breaks from the "dreamy blue sea of sameness" (Big Human 2026) that dominates wellness apps. Chocolate Plum (#554348) base is warm, grounded, and distinctive — signals energy over passivity | Medium | Full Material 3 `ColorScheme` override; every component restyled. Zero gradients/translucency is a strong differentiator |
| **Bento Grid layouts with 24dp rounded corners** | Encodes visual hierarchy through card size rather than color or typography alone. Users scan 23% faster on modular layouts (Nielsen Norman Group). 67% of top products use this pattern in 2026 | Medium | `LazyVerticalGrid` with custom `GridItemSpan` for varied card sizes. 24dp corner radius is on the larger end (Apple uses 20dp) — creates softer, more approachable feel |
| **Hand-drawn linear illustrations with charcoal-grain textures** | Adds warmth and personality without gamification. Line art is trending in wellness (DrawInk, GoLite). Charcoal-grain gives artisanal, human feel vs. sterile vector art | Medium-High | New drawable assets needed. Consider SVG vector drawables for scalability. Grain texture via `Shader` or pre-rendered PNG overlays. Must work on dark Chocolate Plum background |
| **Dedicated feature pages (Screen Time, Eye Health, Posture)** | Most wellbeing apps cram everything into one dashboard. Dedicated pages signal depth and respect for each health dimension. Reduces cognitive load per screen | Medium | New screen composables; data already exists in ViewModels. Each page follows same bento pattern: stats then charts then settings then exercises |
| **Floating AI Chatbot FAB** | Persistent access to coaching without navigation friction. Lime Cream (#c8d96f) FAB creates a single high-contrast action point. Accessible from all 5 tabs | Low | Existing `ChatViewModel` + `ChatbotScreen`; needs FAB wrapper and navigation integration |
| **Redesigned bubble overlay with categorized indicators** | Persistent presence is MindfulFlow's signature. Categorized indicators (screen time, eye health, posture) in expandable sections make it an at-a-glance health dashboard, not just a timer | Medium | Existing `OverlayService` + `MindfulBubble`; needs full visual overhaul with new palette, expand/collapse sections, proper layout |
| **Exercise recommendations per feature area** | Contextual exercises (eye exercises on Eye Health page, posture stretches on Posture page) close the loop from awareness to action | Low | Existing `ExerciseViewModel` + ExoPlayer; needs integration into feature page bento cards |
| **Cumulative progress markers (not punitive streaks)** | "Streaks are out, nudges are in" (Gapsy Studio 2026). Cumulative markers avoid shame spirals when users miss days. Aligns with wellness best practices | Low | Existing streak logic needs refactor to cumulative. Copy changes: "7 total mindful days" vs. "7-day streak" |
| **Illustrated onboarding and auth** | Most wellness app onboarding is stock photos or flat icons. Hand-drawn illustrations create emotional connection from first launch | Medium | New illustration assets for each onboarding screen + auth states. Must match charcoal-grain style |

## Anti-Features

Features to explicitly NOT build.

| Anti-Feature | Why Avoid | What to Do Instead |
|--------------|-----------|-------------------|
| **Gradients or translucency** | Directly contradicts the "solid-saturation" design system. Creates visual noise on dark backgrounds. Makes the app feel dated (2020-era Material Design) | Use solid colors only. Depth through card elevation (shadow) and size hierarchy, not transparency |
| **Heavy gamification (points, leaderboards, achievements)** | 70% of users abandon wellness apps that feel like another task (Gapsy Studio). Gamification triggers shame when streaks break. Conflicts with "awareness, not punishment" philosophy | Use cumulative progress markers, gentle encouragement copy, and lightweight visual feedback |
| **Social/community features** | Out of scope per PROJECT.md. Adds complexity, privacy concerns, and shifts focus from personal wellbeing to social comparison | Keep it single-user. AI coaching provides the "companion" feeling without social overhead |
| **Punitive streak resets** | Broken streaks trigger shame spirals in wellness contexts. "Reset to 0" feels like failure, not a fresh start | Track cumulative totals. Frame re-engagement as resilience: "Welcome back — you've done this 23 times total" |
| **Overcrowded bento grids (more than 12 visible cards)** | "When everything competes for attention, nothing wins" (Landdding 2026). More than 12 cards loses organizational benefits | Max 6-8 cards per screen. Use progressive disclosure: tap a card to see details, do not show everything at once |
| **Aggressive notifications** | Wellness app notifications that feel demanding increase abandonment. Users open wellbeing apps in depleted states | Gentle nudges with configurable frequency. Respect quiet hours strictly. Default to opt-in for non-critical alerts |
| **High-vibrancy red/orange for alerts** | High-vibrancy warm colors trigger stress responses. In wellness contexts, even "warning" states should feel supportive | Use muted berry or terracotta tones for warnings. Lime Cream (#c8d96f) for positive/active states. Dodger Blue (#90bede) for focus/action |
| **Layout shifts between app updates** | "Predictability is the quiet antidote to anxiety" (Gapsy Studio). Users in stressed states need stable, familiar interfaces | Keep navigation positions fixed. Announce layout changes in onboarding if unavoidable. Never move core actions |
| **Complex forms or multi-step flows** | Cognitive accessibility: users in depleted states cannot handle complex input | Single-tap toggles, progressive disclosure, auto-save partial input. Max 2 fields per screen in settings |

## Feature Dependencies

```
Bento Grid Layout Component -> All screen redesigns (Home, Screen Time, Eye Health, Posture, Profile)
Material 3 ColorScheme (Chocolate Plum) -> All composables, Vico charts, bubble overlay
Hand-drawn Illustration Assets -> Onboarding, Auth, Empty States, Home greeting
Navigation Restructure (5 tabs) -> All screen routing, bottom bar, FAB placement
ScreenTimeViewModel -> Screen Time page stats, charts, exercise recommendations
ExerciseViewModel -> Exercise cards on all three feature pages
ChatViewModel -> Floating FAB -> ChatbotScreen
AppCategoryRepository -> Category-colored cards on Screen Time page
OverlayService -> Redesigned bubble with new palette and categorized indicators
UserProfile (Firestore) -> Personalized greeting, Profile page
Vico Charts -> Restyled to new color palette on all feature pages
DataStore Preferences -> Tracking toggle, quiet hours, thresholds (all settings pages)
```

## MVP Recommendation

Prioritize in this order:

1. **Material 3 ColorScheme overhaul** — Everything else depends on the palette. Do this first.
2. **Bento Grid layout component** — Reusable card system that all screens share. Build once, use everywhere.
3. **Navigation restructure (5 tabs + FAB)** — Structural change that affects routing. Do before screen redesigns.
4. **Home screen redesign** — First screen users see. Sets the tone for the entire app.
5. **Screen Time page** — Most-used feature. Stats + charts + settings + exercises.
6. **Eye Health page** — Same pattern as Screen Time. Faster once pattern is established.
7. **Posture page** — Same pattern. Fastest of the three feature pages.
8. **Profile page** — Simplest screen. User management + system settings.
9. **Bubble overlay redesign** — Persistent feature, but does not block other work.
10. **Illustration assets** — Can be done in parallel with screen work. Start with placeholders.
11. **Onboarding redesign** — Depends on illustrations. Do after core screens are stable.
12. **Auth screens redesign** — Depends on illustrations. Lowest priority (users see it once).

Defer:
- **Custom grain texture shaders** — Start with PNG overlays. Shaders add complexity for marginal gain on mid-range devices (minSdk 26).
- **Adaptive "low-energy mode"** — Valuable but requires state detection logic. Phase after core redesign ships.
- **Wearable/biometric integration** — Out of scope for v3.0.

## Complexity Notes by Feature Category

### Color System (Medium)
- Full `ColorScheme` override in `Theme.kt`
- Every `MaterialTheme.colorScheme.*` reference audited
- Vico chart colors need custom `ChartStyle` override
- Bubble overlay colors hardcoded in service — refactor to theme-aware

### Bento Grid (Medium)
- `LazyVerticalGrid` with `GridItemSpan` for varied card sizes
- 24dp corner radius on all cards (`RoundedCornerShape(24.dp)`)
- Consistent 16dp gap between cards (mobile-optimized from 12-24dp research range)
- Card internal structure: icon/label top, data middle, action/detail bottom
- Reusable `BentoCard` composable with variants (stat, chart, settings, exercise)

### Illustrations (Medium-High)
- SVG vector drawables preferred for scalability
- Charcoal-grain texture: pre-rendered PNG overlay or runtime `Shader`
- Must work on Chocolate Plum (#554348) background — line art in light tones
- Estimated 15-20 unique illustrations needed (onboarding x4, auth x2, empty states x5, home greeting x1, encouragement x3-5)

### Navigation (Low)
- `Screen` sealed class update: 5 tabs + chatbot route
- `NavHost` destination update
- `NavigationBar` with 5 `NavigationBarItem`
- FAB: `Scaffold(floatingActionButton = ...)` with Lime Cream color

### Bubble Overlay (Medium)
- `OverlayService` composable rebuild
- Expand/collapse sections with animation
- Categorized indicators: screen time counter, eye health status, posture score
- New color palette integration
- Haptic feedback on expand/collapse

### Vico Charts (Medium)
- Custom `ChartStyle` with Chocolate Plum palette
- Axis labels, grid lines, data points all restyled
- Bar charts (screen time), line charts (blink rate), potential new posture chart
- Legend and tooltip restyling

## What Makes a Wellness App UI Feel Premium vs Cheap

### Premium Signals
- **Consistent corner radii** — 24dp everywhere, not mixed 8dp/16dp/24dp
- **Solid colors only** — No gradients, no translucency. Confidence in the palette
- **Generous spacing** — 16dp gaps, 24dp card padding. White space = luxury
- **Hand-crafted illustrations** — Custom line art vs. stock vector characters
- **Haptic feedback** — Subtle vibrations on meaningful interactions
- **Predictable navigation** — Tabs never move, actions always in expected places
- **Cumulative progress** — "23 mindful days total" vs. "3-day streak" (forgiving)
- **Contextual exercises** — Right exercise at right time, not a generic list
- **Persistent AI companion** — FAB always accessible, not buried in a tab

### Cheap Signals
- **Mixed corner radii** — Feels assembled, not designed
- **Gradients and glassmorphism** — Dates the app to 2020-2022
- **Cramped layouts** — Cards touching edges, no breathing room
- **Stock illustrations** — Generic "person meditating" vectors
- **No haptic feedback** — Feels dead, unresponsive
- **Shifting navigation** — "Where did the settings go?"
- **Punitive streaks** — "You lost your 14-day streak!" (shame-inducing)
- **Generic exercise list** — Same stretches regardless of context
- **Buried AI chat** — Hidden behind 3 taps in a settings menu

## Sources

- Gapsy Studio, "Mental Health App Design: Best Practices for User Retention and Clinical Safety" (January 2026) — https://gapsystudio.com/blog/mental-health-app-design/
- Big Human, "6 Trends in Mindfulness App Design in 2026" (December 2025) — https://www.bighuman.com/blog/trends-in-mindfulness-app-design
- Landdding, "Bento Grid Design – The Complete Guide" (January 2026) — https://landdding.com/blog/blog-bento-grid-design-guide
- SaaSFrame, "Designing Bento Grids That Actually Work: A 2026 Practical Guide" (February 2026) — https://www.saasframe.io/blog/designing-bento-grids-that-actually-work-a-2026-practical-guide
- DEV Community, "LazyVerticalGrid and StaggeredGrid: Compose Grid Layout Guide" (March 2026) — https://dev.to/myougatheaxo/lazyverticalgrid-staggeredgrid-compose-grid-layout-guide-419l
- DesignRush, "Best Health and Wellness App Designs of 2026" — https://www.designrush.com/best-designs/apps/health-wellness
- GetIllustrations, "Drawing Wellness Illustrations — 50 Calm Vector Designs" — https://getillustrations.com/illustration-pack/wellness-vector-illustrations
