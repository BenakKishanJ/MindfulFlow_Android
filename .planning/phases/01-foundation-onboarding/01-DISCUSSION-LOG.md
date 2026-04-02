# Phase 01: Foundation & Onboarding - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-03-29
**Phase:** 01-foundation-onboarding
**Areas discussed:** Onboarding Flow, Permission Flow, Visual Redesign, Overlay Enhancements

---

## Onboarding Flow

| Option | Description | Selected |
|--------|-------------|----------|
| Welcome → Permissions → Thresholds → Categorization review | 4 screens covering all setup | ✓ |
| Welcome → Permissions → Thresholds | 3 screens, skip categorization review | |
| Let me describe | Different structure | |

**User's choice:** 4-screen flow: Welcome → Permissions → Thresholds → Categorization review

| Option | Description | Selected |
|--------|-------------|----------|
| App purpose + key benefits | Welcome screen explains what MindfulFlow does and why | ✓ |
| App purpose + quick stats preview | Show mock dashboard | |
| Let me describe | Different approach | |

**User's choice:** Welcome screen communicates app purpose + key benefits

| Option | Description | Selected |
|--------|-------------|----------|
| Skip with sensible defaults | User can skip, use defaults | |
| Skip but no tracking until setup | User can skip but no tracking | |
| No skip option | Must complete onboarding | ✓ |

**User's choice:** No skip option — users must complete onboarding

---

## Permission Flow

| Option | Description | Selected |
|--------|-------------|----------|
| Usage stats → Camera → Overlay | Request in order of core importance | ✓ |
| Overlay → Usage stats → Camera | Easiest first | |
| All at once | Present all on one screen | |

**User's choice:** Usage stats → Camera → Overlay

| Option | Description | Selected |
|--------|-------------|----------|
| Explain before each request | Show WHY before system prompt | ✓ |
| Direct system prompts | No explanation | |
| One explanation page | Explain all, then request | |

**User's choice:** Explain before each request

| Option | Description | Selected |
|--------|-------------|----------|
| Continue with reduced features | App works with whatever was granted | ✓ |
| Block until granted | Can't proceed without all | |
| Let me describe | Different approach | |

**User's choice:** Continue with reduced features if permission denied

---

## Visual Redesign

| Option | Description | Selected |
|--------|-------------|----------|
| Soft greens + warm neutrals | Sage, cream, soft gray — Headspace-like | ✓ |
| Cool blues + whites | Clean, clinical — Apple Health-like | |
| Let me describe | Specific palette | |

**User's choice:** Soft greens + warm neutrals

| Option | Description | Selected |
|--------|-------------|----------|
| System font (default) | No custom typeface dependency | ✓ |
| Custom font | Inter, Nunito, etc. | |
| Let me describe | Specific font | |

**User's choice:** System font (default)

| Option | Description | Selected |
|--------|-------------|----------|
| Rounded corners (12-16dp) | Soft, approachable | ✓ |
| Sharp/minimal corners (4-8dp) | Structured, clinical | |
| Fully rounded (pill/circle) | Very soft, playful | |

**User's choice:** Rounded corners (12-16dp)

| Option | Description | Selected |
|--------|-------------|----------|
| Keep cat mascots | Temporary placeholders, refresh later | ✓ |
| Remove mascots | Drop entirely | |
| Replace with abstract icons | Eye icon, clock icon, etc. | |

**User's choice:** Keep cat mascots as temporary placeholders

---

## Overlay Enhancements

| Option | Description | Selected |
|--------|-------------|----------|
| Screen time + eye health + snooze | Minimal state with all three | ✓ |
| Screen time only | Just counter | |
| Full stats mini-dashboard | All data at a glance | |

**User's choice:** Screen time counter + eye health status + snooze button

| Option | Description | Selected |
|--------|-------------|----------|
| 30 min snooze | Hide for 30 minutes | ✓ |
| 1 hour snooze | Hide for 1 hour | |
| Until next app switch | Hide until app change | |

**User's choice:** 30 minute snooze

| Option | Description | Selected |
|--------|-------------|----------|
| Auto-minimize on fullscreen | Detect fullscreen/video apps | ✓ |
| Manual hide only | User dismisses manually | |
| Never auto-hide | Always visible | |

**User's choice:** Auto-minimize on fullscreen apps

| Option | Description | Selected |
|--------|-------------|----------|
| Haptic + visual nudge | Bubble pulses with vibration | ✓ |
| Haptic only | Just vibration | |
| Visual only | Color/animation change | |

**User's choice:** Haptic + visual nudge

---

## the agent's Discretion

- Onboarding screen animations (page transitions, entrance animations)
- Exact shade values for green/neutral palette
- Threshold preset values (exact minutes for Strict/Moderate/Relaxed)

## Deferred Ideas

- Heavy gamification (points, achievements, leaderboards)
- Social/community features
- Custom mascot replacement
- Adaptive thresholds that learn from user data
- Focus mode sessions
- Breathing exercises
