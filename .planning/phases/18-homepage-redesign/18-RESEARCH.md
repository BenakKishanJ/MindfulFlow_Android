# Phase 18: Homepage Redesign - Research

**Researched:** 2026-04-10
**Domain:** Jetpack Compose UI redesign, bento grid layouts, Material3 theming
**Confidence:** HIGH

## Summary

The HomeScreen currently uses a LazyColumn layout with StatCard and QuickLinkCard components. The V3.0 color palette is already defined in Color.kt and applied via the MaterialTheme in Theme.kt. The existing BentoCard component supports both active/inactive states with appropriate color mapping.

**Primary recommendation:** Enhance the existing HomeScreen with better color application from V3.0 palette, add explicit quick action buttons for tracking and AI chat, and refine the bento-style layout to be more grid-like with proper card backgrounds using the semantic colors (TeaGreen for screen time, FrozenWater for eye health, WillowGreen for posture).

## Standard Stack

### Core
| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| Jetpack Compose BOM 2025.07.00 | 2025.07.00 | UI toolkit | Primary UI framework |
| Material3 | via BOM | Design system | Already integrated |
| androidx.compose.foundation.layout | via BOM | Layout primitives | Row, Column, LazyColumn |

### Existing Components
| Component | Location | Purpose |
|-----------|----------|---------|
| BentoCard.kt | ui/components/ | Reusable card with active/inactive states |
| StatCard.kt | ui/components/ | Metric display with trend indicator |
| QuickLinkCard.kt | ui/components/ | Navigation shortcuts |

### Palette (V3.0 - Already Defined)
| Color | Hex | Usage |
|-------|-----|-------|
| Canvas | #F5F7F2 | Screen background |
| Black | #040403 | onBackground, hero cards |
| Cerulean | #437F97 | Primary CTA, progress bars |
| FrozenWater | #D0F4EA | Eye health card BG |
| TeaGreen | #E8FCC2 | Screen time card BG |
| WillowGreen | #B1CC74 | Posture card BG, streak |

## Architecture Patterns

### Current Layout Structure
```
LazyColumn
├── Greeting header (Canvas bg)
├── Placeholder illustration box (surfaceVariant)
├── Stats Row 1: Screen Time + Blink Rate (StatCard with BentoCard)
├── Stats Row 2: Posture + Streak (StatCard with BentoCard)
├── Quick Links section
│   ├── Row: Screen Time + Eye Health
│   └── Row: Posture + Exercises
├── Tracking status card (conditional)
├── Permission warning (conditional)
└── Bottom spacer
```

### Recommended Enhanced Structure
```
LazyColumn (16dp horizontal padding)
├── Greeting Header
│   ├── "Good morning/afternoon/evening, {username}"
│   └── "EEEE, MMMM d" (e.g., "Friday, April 10")
├── Daily Summary Section (BentoGrid-style)
│   ├── Main Hero Card: Today's Screen Time (TeaGreen bg)
│   ├── Secondary Cards Row:
│   │   ├── Blink Rate (FrozenWater bg)
│   │   └── Posture (WillowGreen bg)
├── Quick Actions Row
│   ├── Start Tracking button (Cerulean)
│   └── Chat with AI button (Cerulean)
├── Quick Links Grid (2x2)
├── Tracking Status Card (conditional)
├── Permission Warning (conditional)
└── Bottom spacer
```

### Key Pattern: Semantic Card Colors
Apply category-specific backgrounds:
- Screen time → TeaGreen (tertiaryContainer)
- Blink rate → FrozenWater (secondaryContainer)
- Posture → WillowGreen (secondary)
- Streak → WillowGreen or Cerulean

## Don't Hand-Roll

| Problem | Don't Build | Use Instead |
|---------|-------------|-------------|
| Card backgrounds | Custom backgrounds | MaterialTheme colorScheme + semantic colors from Color.kt |
| Layout grid | Custom grid calculations | Simple Row with weight-based columns |
| Trend indicators | Custom icons | StatCard built-in trend support |

## Common Pitfalls

### Pitfall 1: Inconsistent Card Colors
**What goes wrong:** All cards look the same, losing visual hierarchy
**Why it happens:** Using default BentoCard without semantic color overrides
**How to avoid:** Apply explicit container colors for each metric type
**Warning signs:** Cards with different meanings look identical

### Pitfall 2: Missing Quick Actions Visibility
**What goes wrong:** Tracking toggle buried in status card, no AI chat shortcut
**Why it happens:** Only showing tracking status when disabled, no AI chat button
**How to avoid:** Always show quick action buttons at top of screen
**Warning signs:** Users must navigate to find key actions

### Pitfall 3: Hardcoded Color References
**What goes wrong:** Using hex codes instead of theme colors
**Why it happens:** Copy-pasting from design specs directly
**How to avoid:** Use MaterialTheme.colorScheme.* or semantic colors from Color.kt
**Warning signs:** Direct Color(0xFF...) usage in composables

## Code Examples

### Pattern: Semantic Card with Custom Background
```kotlin
// Source: Based on BentoCard + Color.kt semantic colors
@Composable
fun MetricCard(
    value: String,
    label: String,
    containerColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = containerColor
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                color = Black // from Color.kt
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = labelColor
            )
        }
    }
}
```

### Pattern: Quick Action Button
```kotlin
// Source: Based on existing button patterns in HomeScreen
@Composable
fun QuickActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Cerulean, // from Color.kt
            contentColor = FrozenWater
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}
```

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| Generic card colors | Semantic category colors | V3.0 palette (Color.kt) | Visual hierarchy |
| LazyColumn only | Enhanced bento-style | This phase | Better layout |
| Hidden quick actions | Prominent quick action buttons | This phase | Better UX |

**Deprecated/outdated:**
- Single-color stat cards (replaced with semantic colors)
- Tracking status only shown when paused (now always visible via quick action)

## Open Questions

1. **Blink rate data source**
   - What we know: BlinkAnalyzer exists in services, HomeScreen shows placeholder "14/min"
   - What's unclear: How to get real-time blink rate into HomeViewModel or pass from service
   - Recommendation: Keep placeholder for now, data integration is Phase 3 (Eye Health)

2. **Posture status data source**
   - What we know: PostureStatusIndicator component exists, HomeScreen shows "Good"
   - What's unclear: How to get real posture data
   - Recommendation: Keep placeholder, data integration is Phase 4 (Posture)

## Environment Availability

> Step 2.6: SKIPPED (no external dependencies — pure UI refactor)

## Validation Architecture

> Note: workflow.nyquist_validation not set in .planning/config.json — treating as enabled.

### Test Framework
| Property | Value |
|----------|-------|
| Framework | None detected (Android-only project) |
| Config file | N/A |
| Quick run command | N/A |
| Full suite command | N/A |

### Phase Requirements → Test Map
| Req ID | Behavior | Test Type | Automated Command | File Exists? |
|--------|----------|-----------|-------------------|-------------|
| HOME-01 | V3.0 palette applied | Manual | Build & verify visual | N/A |
| HOME-02 | Daily summary displayed | Manual | Build & verify visual | N/A |
| HOME-03 | Quick actions visible | Manual | Build & verify visual | N/A |
| HOME-04 | Bento-style layout | Manual | Build & verify visual | N/A |

### Wave 0 Gaps
- None — this is a UI-only phase with no new test infrastructure needed

## Sources

### Primary (HIGH confidence)
- Color.kt — V3.0 palette definition
- Theme.kt — MaterialTheme colorScheme mapping
- BentoCard.kt — Existing component implementation
- StatCard.kt — Existing metric display component

### Secondary (MEDIUM confidence)
- HomeScreen.kt — Current implementation (for reference)

### Tertiary (LOW confidence)
- N/A

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH - All components exist, no new dependencies
- Architecture: HIGH - Clear pattern using existing components
- Pitfalls: HIGH - Common issues well-documented in codebase

**Research date:** 2026-04-10
**Valid until:** 30 days (stable UI phase)