# Phase 19: Bubble Integration — Context

## Phase Goal
Enhance the MindfulBubble overlay to display comprehensive real-time data during tracking.

## What Already Exists

### Bubble Components (Existing)
- **MindfulBubble.kt** (`ui/components/MindfulBubble.kt:43-327`)
  - Collapsed state: 60dp circular bubble with mascot image, distraction time counter
  - Expanded state: 260dp wide card with 3 sections (Screen Time, Eye Health, Posture)
  - Animations: Alert pulse, expand/collapse, status color transitions
  - Drag gesture support with edge snapping
  - Snooze 30-min button
  - Opens exercises on posture poor state

- **OverlayService.kt** (`services/OverlayService.kt:45-322`)
  - WindowManager-based overlay rendering via ComposeView
  - Foreground service with notification
  - Snooze functionality with DataStore persistence
  - Fullscreen app auto-hide logic (YouTube, Netflix, games)
  - Haptic feedback patterns per AlertType

- **InterventionManager.kt** (`InterventionManager.kt:22-56`)
  - Singleton object with StateFlow<InterventionState>
  - Fields: currentCategory, distractionTimeMinutes, ocularStatus, bpm, alertType, postureStatus, eulerAngleX

### Data Flow (Existing)
1. **ContextEngineService** tracks usage stats every 5s, updates InterventionManager
2. **OverlayService** observes InterventionManager.state, renders bubble
3. **MindfulBubble** composes UI from InterventionState

## User Requirements (From ROADMAP.md Phase 19)
- Show screen time in bubble overlay
- Display threshold proximity
- Show distraction time
- Real-time updates during tracking
- Sync with eye health and posture screens — show current state + time of sample
- Add "Rescan" button to run camera engine immediately
- Restructure expanded bubble with 3 bento cards (Screen Time, Eye, Posture)
- Show time of next automatic scan
- Collapsed bubble shows state via images only

## Gap Analysis

### What Currently Displays in Bubble
| Field | Source | Displayed? |
|-------|--------|------------|
| distractionTimeMinutes | InterventionManager | ✅ Lines 161, 302 |
| currentCategory | InterventionManager | ✅ Line 168 |
| bpm | InterventionManager | ✅ Line 192 |
| ocularStatus | InterventionManager | ✅ Lines 115-127 |
| postureStatus | InterventionManager | ✅ Line 214 |

### What's NOT Currently Displayed
1. **Threshold proximity** — User has threshold (30min distraction default), but bubble doesn't show how close to threshold
2. **Total screen time** — Only distraction time shown, not total device usage
3. **Time of sample** — When was the last eye/posture scan taken?
4. **Next scan time** — When is the next automatic scan scheduled?
5. **Rescan button** — Manual trigger for immediate camera scan
6. **Bento card layout** — Expanded bubble structured as 3 bento cards

### Expanded Bubble Restructure (User Requested)
- **3 Bento Cards:**
  1. **Screen Time** — Total time + threshold proximity + time left
  2. **Eye Health** — BPM + ocular status + time of sample + next scan
  3. **Posture** — Posture status + time of sample + next scan
- **Rescan button** — Triggers immediate ContextEngineService scan
- **Next scan indicator** — Shows "Next scan: X:XX" timestamp
- **Collapsed bubble** — Shows state via images only (compact)

### Design Decisions (Just Made)
- **Icon style:** Icons + minimal text — Large icons with small labels
- **Card content:** Minimal — 1 main stat + timestamp per card
- **Visual:** Clean & minimal (Headspace/Apple Health inspired)

### Scan Interval Configuration (TWO Settings)

#### 1. Scan Duration
- **What:** How long each scan session lasts (camera open, analyzing)
- **Range:** 15 - 60 seconds
- **Default:** 15 seconds
- **Stored:** DataStore + Firestore
- **UI:** Profile/Settings screen

#### 2. Time Between Scans (Interval)
- **What:** Wait time before next automatic scan
- **Range:** 30 seconds - 5 minutes
- **Default:** 2 minutes (distraction), 5 minutes (normal)
- **Distraction mode:** More frequent
- **Normal mode:** Less frequent
- **Stored:** DataStore + Firestore
- **UI:** Profile/Settings screen

#### Display in Screens
- **Eye Screen:** "Next scan: HH:MM AM/PM"
- **Posture Screen:** "Next scan: HH:MM AM/PM"
- **Bubble:** Per-card timestamp + next scan time

### State Storage
- **InterventionManager:** In-memory (current session)
- **DataStore:** Persisted settings + recent state
  - Scan intervals (distraction: 30s-2min, normal: 1-5min)
  - Thresholds (daily limit, quiet hours)
  - Last state: timestamps + current BPM, posture, category
- **Firestore:** User document with settings + state (cloud backup)

### Rescan Implementation
- **Manual trigger:** Button in expanded bubble calls ContextEngineService method
- **Immediate:** Runs camera scan + blink detection + posture check
- **Updates:** InterventionState with new timestamps + values

## Decision Points

### D-01: Show threshold proximity
**Option A:** Show percentage (e.g., "80% of 30min")
**Option B:** Show remaining time (e.g., "6 min left")
**Option C:** Show visual progress bar in bubble

**Decision:** Option B — show remaining time ("X min left"). Matches ROADMAP requirement "Display threshold proximity" and is cleaner than percentage for time-based thresholds.

### D-02: Show total screen time
**Option A:** Add new section for total screen time
**Option B:** Show alongside distraction time in existing section

**Decision:** Option B — add to existing Screen Time section as secondary value. Minimizes UI complexity while providing the information.

### D-03: Real-time update indicator
**Option A:** Show "Live" badge
**Option B:** Show last update timestamp
**Option C:** No indicator (updates are automatic)

**Decision:** Option C — no indicator. The 5-second polling from ContextEngineService provides sufficient real-time feel. Adding indicators adds visual noise.

### D-04: Rescan Button
**Option A:** Show always in expanded bubble
**Option B:** Show only when needed (low confidence, manual refresh)

**Decision:** Option A — always visible in expanded bubble for immediate access

### D-05: Time Display Format
**Option A:** Show "Last: 2:30 PM" 
**Option B:** Show "Updated 5 min ago"

**Decision:** Option A — "Last: HH:MM AM/PM" is more precise and actionable

## Constraints
- Keep bubble usable on small screens (60dp collapsed, 260dp expanded)
- Maintain current animation quality
- Don't block touch events (FLAG_NOT_FOCUSABLE)
- Handle case where threshold is not configured (default to 30min)

## Implementation Approach
1. **Data Layer:**
   - Extend InterventionState with timestamp fields (lastEyeScan, lastPostureScan, nextScheduledScan)
   - Add thresholdMinutes and totalScreenTime fields
   - Add rescan trigger method

2. **Bubble UI (MindfulBubble):**
   - Restructure expanded state to 3 bento cards with proper spacing
   - Add time-of-sample display for Eye and Posture
   - Add "Next scan: X:XX" timestamp
   - Add Rescan button composable
   - Collapsed state shows images only

3. **Service (ContextEngineService):**
   - Add manual rescan endpoint
   - Publish next scan timestamp
   - Update state on rescan trigger

4. **No changes to OverlayService** — Observes state automatically via StateFlow

## Deferred Ideas (Out of Scope for This Phase)
- Customizable bubble colors/themes
- Multiple bubbles (family/partner tracking)
- Bubble history/statistics view
- Bubble widgets for home screen