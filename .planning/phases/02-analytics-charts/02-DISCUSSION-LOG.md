# Phase 02: Analytics & Charts - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-04-02
**Phase:** 02-analytics-charts
**Areas discussed:** Chart Library & Chart Types

---

## Chart Library

| Option | Description | Selected |
|--------|-------------|----------|
| Vico 3.0.3 | Upgrade from v1.15.0 in version catalog. Compose-native, actively maintained. | ✓ |
| Custom Canvas charts | No dependency, full control, more work | |
| Let me describe | Different library | |

**User's choice:** Vico 3.0.3

## Chart Types

| Option | Description | Selected |
|--------|-------------|----------|
| Bar chart for screen time | Daily/weekly/monthly trends | ✓ |
| Line chart for blink rate | Continuous trend over time | ✓ |
| Donut/pie for category breakdown | Distraction vs productivity vs utility | |
| Card-based metrics (no charts) | Progress rings, cards, trend arrows | |

**User's choice:** Bar chart for screen time, line chart for blink rate

## Screen Layout

| Option | Description | Selected |
|--------|-------------|----------|
| Enhance existing InsightsScreen | Replace camera preview + blink counter with analytics dashboard | ✓ |
| New separate screen | Keep InsightsScreen as-is, add new screen | |
| Charts on HomeScreen | Show charts on home, InsightsScreen for eye health | |

**User's choice:** Enhance existing InsightsScreen

## Timeframe Selector

| Option | Description | Selected |
|--------|-------------|----------|
| Day/Week/Month toggle | Three toggle buttons at top of analytics | ✓ |
| Swipeable tabs | Daily | Weekly | Monthly | |
| Default weekly with drill-down | Default to weekly, expand to daily/monthly | |

**User's choice:** Day/Week/Month toggle

## Aggregation Layer

| Option | Description | Selected |
|--------|-------------|----------|
| Daily aggregate in DataStore | WorkManager runs at midnight, stores in DataStore | ✓ |
| On-demand aggregation | Aggregate on first screen open, cache results | |
| Something else | Different approach | |

**User's choice:** Daily aggregate in DataStore via WorkManager

## Comparative Insights

| Option | Description | Selected |
|--------|-------------|----------|
| Comparison cards | "You used 2hrs more today vs your 7-day average" | ✓ |
| Detailed category comparisons | Breakdown of which categories changed, by how much | |
| Trends only, no comparisons | Just show trends, no comparison text | |

**User's choice:** Simple comparison cards

## Eye Health Confidence

| Option | Description | Selected |
|--------|-------------|----------|
| Confidence badge + hide below threshold | Show "High/Low confidence" badge, hide value below 50% | ✓ |
| Always show, no confidence | Always show blink data, no indicator | |
| Something else | Different approach | |

**User's choice:** Confidence badge + hide below 50% threshold

---

## Agent's Discretion

- Chart animation duration and easing
- Exact layout ordering (charts above camera, or vice versa)
- WorkManager scheduling time (midnight vs configurable)

## Deferred Ideas

- Donut/pie chart for category breakdown (needs AI categorization first)
- Export/share reports (v2)
- Drill-down from chart to app-level detail (Phase 3 or v2)
- Real-time analytics (not daily aggregation)
