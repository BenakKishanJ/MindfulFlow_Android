# Phase 18: Homepage Redesign - Plan

**Phase:** 18
**Name:** Homepage Redesign
**Status:** Ready for Execution

## Goals

1. Redesign HomeScreen with V3.0 palette
2. Show daily summary (screen time, blink rate, posture)
3. Add quick actions (start tracking, AI chat)
4. Implement bento-style layout with key metrics

## Tasks

### Task 1: Enhance Greeting Header with V3.0 Styling
**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt`

**Changes:**
- Apply V3.0 typography scale (already using 28sp for greeting, 14sp for date)
- Add proper spacing (4dp top padding for date)
- Ensure color scheme usage: `MaterialTheme.colorScheme.onBackground` for greeting, `MaterialTheme.colorScheme.onSurfaceVariant` for date

**Verification:** Build and verify greeting displays with correct colors

---

### Task 2: Create Daily Summary Section with Semantic Colors
**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt`

**Changes:**
- Replace existing stats rows with a more prominent daily summary section
- Create a hero card for screen time using TeaGreen background
- Create side-by-side cards for blink rate (FrozenWater) and posture (WillowGreen)
- Use semantic label colors from Color.kt: ScreenTimeLabel, EyeHealthLabel, PostureGoodLabel

**Code structure:**
```kotlin
// Daily Summary Section
item {
    // Hero Card: Screen Time
    MetricCard(
        value = screenTimeFormatted,
        label = "Today's Screen Time",
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        labelColor = ScreenTimeLabel,
        modifier = Modifier.fillMaxWidth()
    )
}

item {
    // Secondary metrics row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetricCard(
            value = blinkRate,
            label = "Blink Rate",
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            labelColor = EyeHealthLabel,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            value = postureStatus,
            label = "Posture",
            containerColor = MaterialTheme.colorScheme.secondary,
            labelColor = PostureGoodLabel,
            modifier = Modifier.weight(1f)
        )
    }
}
```

**Verification:** Verify each metric card uses correct background color

---

### Task 3: Add Quick Action Buttons
**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt`

**Changes:**
- Add a new row with two prominent buttons after the daily summary
- "Start/Stop Tracking" button - toggles tracking via profileViewModel
- "Chat with AI" button - navigates to chatbot screen
- Use Cerulean for buttons with FrozenWater content color
- 48dp height, 16dp corner radius

**Code structure:**
```kotlin
// Quick Actions
item {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = { 
                if (isTrackingEnabled == true) {
                    context.startService(Intent(context, ContextEngineService::class.java))
                    profileViewModel.toggleTracking(context, true)
                } else {
                    profileViewModel.toggleTracking(context, false)
                }
            },
            modifier = Modifier.weight(1f).height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cerulean,
                contentColor = FrozenWater
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                imageVector = if (isTrackingEnabled == true) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isTrackingEnabled == true) "Stop Tracking" else "Start Tracking")
        }
        
        Button(
            onClick = { navController.navigate(Screen.Chatbot.route) },
            modifier = Modifier.weight(1f).height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cerulean,
                contentColor = FrozenWater
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Chat with AI")
        }
    }
}
```

**Verification:** Verify both buttons are visible and navigate correctly

---

### Task 4: Refine Quick Links Section
**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt`

**Changes:**
- Add section header "Quick Links" with 18sp, SemiBold weight
- Keep existing 2x2 grid layout
- Consider adding semantic card backgrounds (optional enhancement)

**Verification:** Verify navigation works to all four destinations

---

### Task 5: Review and Clean Up Existing Cards
**Files to modify:**
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt`

**Changes:**
- Keep tracking status card (shows when tracking is paused) - this is important UX
- Keep permission warning card - critical for functionality
- Ensure proper 80dp bottom spacer for navigation bar

**Verification:** Verify conditional cards work correctly

---

## File Modifications Summary

| File | Changes | Type |
|------|---------|------|
| `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt` | Complete redesign with V3.0 palette, daily summary, quick actions | Modify |

## Dependencies

- All existing dependencies (Jetpack Compose, Material3) - no new dependencies
- Existing ViewModels (ScreenTimeViewModel, ProfileViewModel, HomeViewModel) - no changes needed
- Existing components (BentoCard, StatCard, QuickLinkCard) - reused, not modified

## Testing

1. **Build verification:** `./gradlew assembleDebug`
2. **Manual verification:**
   - Greeting shows correct time-based message
   - Daily summary shows screen time in TeaGreen card
   - Blink rate shows in FrozenWater card
   - Posture shows in WillowGreen card
   - Quick action buttons are visible and functional
   - Quick links navigate correctly
   - Tracking status card appears when paused
   - Permission warning appears when needed

## Notes

- Blink rate and posture values are placeholders - real data integration handled in later phases
- Tracking toggle logic reuses existing profileViewModel.toggleTracking()
- AI chat navigation uses existing Screen.Chatbot route