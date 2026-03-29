# Pitfalls Research

**Domain:** Android digital wellbeing app
**Researched:** 2026-03-29
**Confidence:** HIGH

## Critical Pitfalls

### Pitfall 1: Screen Time Threshold Tuning

**What goes wrong:**
Arbitrary alert thresholds (e.g., 30 minutes on social media) cause users to either ignore alerts (too frequent) or not receive them when needed (too lenient). Hard-coded thresholds don't account for individual usage patterns.

**Why it happens:**
Developers pick "reasonable" numbers without data. Competitors use fixed defaults without personalization. Users have wildly different baseline usage.

**How to avoid:**
- Start with research-backed defaults (e.g., 30 min/day for social, 2 hrs/day total)
- Allow user configuration during onboarding
- Consider adaptive thresholds: use the user's first week of data to set personalized limits
- Provide presets (Strict/Moderate/Relaxed) rather than forcing users to pick exact numbers

**Warning signs:**
- Users disable notifications within the first week
- Alert frequency feels random
- No configuration option exists

**Phase to address:**
Phase 1 (Onboarding) — threshold configuration must be part of initial setup

---

### Pitfall 2: Blink Detection Accuracy & Privacy

**What goes wrong:**
Blink detection produces unreliable results due to lighting conditions, glasses, face angle, or camera obstruction. Users feel uncomfortable with camera always-on. False positives erode trust.

**Why it happens:**
ML Kit Face Mesh is sensitive to environmental factors. Developers assume continuous camera access works in all conditions. Users don't understand why camera is needed.

**How to avoid:**
- Sample periodically (existing pattern: bind/unbind camera periodically) rather than continuous
- Show confidence levels, not just blink counts
- Clearly explain camera usage in onboarding with opt-out
- Provide fallback: manual eye break reminders if camera is disabled
- Don't show blink data if confidence is below threshold

**Warning signs:**
- Blink counts fluctuate wildly between sessions
- Users report eye health data as "wrong"
- Camera permission denied at high rates

**Phase to address:**
Phase 1 (Onboarding) — permission explanation and opt-in; Phase 2 (Analytics) — confidence-based data display

---

### Pitfall 3: Notification Fatigue

**What goes wrong:**
App sends too many alerts/notifications, causing users to disable notifications entirely or uninstall. The "wellbeing" app becomes a source of stress.

**Why it happens:**
Developers want to be helpful, so they alert for everything: screen time, blink rate, app switches, streaks, achievements. Each feature adds its own notification channel, but users experience them as one app spamming them.

**How to avoid:**
- Cap daily notification count (e.g., max 3-5 nudges per day)
- Use a notification priority system: critical (exceeded limit) > important (approaching limit) > informational (daily summary)
- Default to fewer notifications, let users opt into more
- Use haptic nudges from overlay instead of push notifications when possible
- Bundle daily summary into one notification

**Warning signs:**
- Notification opt-out rates above 20%
- Users describe the app as "nagging"
- Multiple notification channels firing simultaneously

**Phase to address:**
Phase 1 (UX/Onboarding) — notification preferences during setup

---

### Pitfall 4: Overlay UX Intrusiveness

**What goes wrong:**
Bubble overlay becomes annoying — blocks content, gets in the way, users disable it. The overlay that's supposed to help becomes the thing they want to get rid of.

**Why it happens:**
Overlay positioning is hard to get right across all apps and screen sizes. Developers default to center-screen or prominent positions. Users have different tolerance levels.

**How to avoid:**
- Default to minimal/collapsed state (small bubble in corner)
- Allow drag-to-reposition (already implemented)
- Auto-minimize during video/fullscreen apps
- Provide "snooze overlay" option
- Use subtle visual changes rather than aggressive animations
- Respect Do Not Disturb mode

**Warning signs:**
- Users disable overlay within first week
- Support tickets about "can't see my content"
- Low engagement with overlay data

**Phase to address:**
Phase 1 (UX) — overlay redesign with minimal default state

---

### Pitfall 5: AI Recommendation Quality

**What goes wrong:**
AI generates generic, unhelpful recommendations ("Try using your phone less!") or contextually inappropriate suggestions ("Do breathing exercises" while user is in a meeting). Users lose trust in the AI.

**Why it happens:**
Gemini API gets minimal context. Developers don't craft good prompts. No feedback loop to improve recommendations. Generic system prompts produce generic output.

**How to avoid:**
- Feed user's actual data into prompts (screen time trends, blink patterns, exercise history)
- Include time-of-day and usage context
- Provide local heuristic fallback for common scenarios (offline, API failure)
- Add thumbs up/down on recommendations to build feedback data
- Suggest specific exercises from the exercises page based on context (e.g., eye exercises when blink rate is low)
- Rate-limit recommendations (don't suggest every session)

**Warning signs:**
- Users ignore AI recommendations
- Same suggestions repeated
- Recommendations feel disconnected from user's actual behavior

**Phase to address:**
Phase 2 (AI Enhancement) — rich prompt engineering with user data context

---

### Pitfall 6: Onboarding Drop-Off

**What goes wrong:**
Users install the app, start onboarding, encounter permission requests (camera, usage stats, overlay), get overwhelmed, and abandon. Or onboarding is too long and they skip through without configuring anything useful.

**Why it happens:**
Android permissions for digital wellbeing are aggressive (PACKAGE_USAGE_STATS requires system settings, SYSTEM_ALERT_WINDOW requires overlay permission). Developers front-load all permissions and configuration.

**How to avoid:**
- Progressive permission requests: ask for critical permissions first, defer optional ones
- Explain WHY each permission is needed before requesting it
- Allow skip-with-defaults: use sensible defaults if user doesn't configure
- Keep onboarding to 3-4 screens max
- Show value before asking for permissions (e.g., "See what apps you use most" before requesting usage stats)

**Warning signs:**
- High install-to-first-use drop-off
- Permissions granted rates below 50%
- Onboarding completion time above 3 minutes

**Phase to address:**
Phase 1 (UX/Onboarding) — this is the primary deliverable

---

### Pitfall 7: App Categorization Accuracy

**What goes wrong:**
AI auto-categorizes apps incorrectly (e.g., marks a productivity app as "distraction" because it has social features). Users lose trust in screen time stats. Manual override is buried in settings.

**Why it happens:**
AI categorization relies on app names and package names, which don't always indicate purpose. Many apps span categories (YouTube can be productive or distracting). Default categories are too rigid.

**How to avoid:**
- Present categorization results for user review during onboarding
- Make manual override prominent and easy (not buried in settings)
- Allow per-session recategorization (e.g., "YouTube is productive right now")
- Learn from user overrides to improve future categorization
- Use a confidence score — ask user to confirm low-confidence categorizations

**Warning signs:**
- Users override more than 30% of AI categorizations
- Screen time stats feel "wrong" to users
- "All my apps are marked as distraction" complaints

**Phase to address:**
Phase 1 (Onboarding) — review categorization during setup

---

### Pitfall 8: Data Privacy and Trust

**What goes wrong:**
Users discover the app tracks their usage patterns, has camera access, and syncs data to Firebase. They feel surveilled rather than helped. Trust is destroyed.

**Why it happens:**
Digital wellbeing apps need sensitive permissions by design. Developers don't adequately communicate what data is collected and why. Cloud sync feels like surveillance.

**How to avoid:**
- Be transparent: privacy policy accessible during onboarding
- Process data locally when possible (blink analysis, usage aggregation)
- Clearly explain what goes to Firebase (profiles, app categories) vs what stays local (usage data, blink counts)
- Allow local-only mode (no cloud sync)
- Don't store raw app usage data in Firestore

**Warning signs:**
- Privacy complaints in reviews
- Users decline cloud sync
- Low trust scores in user feedback

**Phase to address:**
Phase 1 (Onboarding) — privacy transparency

## Technical Debt Patterns

| Shortcut | Immediate Benefit | Long-term Cost | When Acceptable |
|----------|-------------------|----------------|-----------------|
| Hard-coded threshold values | Quick to implement | Every change needs code update + release | Never — use DataStore from day one |
| Inline DataStore reads in Composables | Simpler code | Tight coupling, untestable | Only for trivial reads |
| No caching for analytics queries | Simpler architecture | Slow screen loads as data grows | Only for v1 with <1 week data |
| Direct Firestore writes from UI | Fewer layers | Can't batch, can't retry, inconsistent | Never |
| Skip onboarding flag check | Saves a screen | No way to show onboarding later | Never |

## Integration Gotchas

| Integration | Common Mistake | Correct Approach |
|-------------|----------------|------------------|
| Gemini API | No timeout/error handling — app hangs on slow network | Coroutine with timeout + fallback to local heuristics |
| UsageStatsManager | Assuming permission is granted | Check permission before access, show explanation if denied |
| ML Kit Face Mesh | Loading model synchronously on main thread | Initialize in service background thread, lazy load |
| VibrationEffect | Not checking `hasVibrator()` | Always check before calling vibrate |
| DataStore | Blocking reads in coroutines without proper scope | Use `data` flow, collect in lifecycle-aware scope |
| Firestore | Unbounded reads (no pagination) | Limit queries, use pagination for history |

## Performance Traps

| Trap | Symptoms | Prevention | When It Breaks |
|------|----------|------------|----------------|
| Continuous camera processing | Battery drain, phone heats up | Periodic sampling (existing pattern) | Continuous use >5 min |
| Loading all analytics at once | Slow screen open, OOM on large datasets | Pre-aggregate with WorkManager, paginate | >30 days of data |
| Recomputing recommendations every session | Slow AI responses, API costs | Cache recommendations, refresh daily | >10 API calls/day per user |
| Unclean overlay lifecycle | Memory leaks, ghost overlays | Proper lifecycle management (existing pattern) | App backgrounded >1 hour |
| Large Firestore syncs on startup | Slow app launch | Incremental sync, local-first reads | >100 documents |

## Security Mistakes

| Mistake | Risk | Prevention |
|---------|------|------------|
| Storing API key in code | API key extraction via APK decompilation | Use `local.properties` + `BuildConfig` (already done) |
| Sending raw usage data to Firestore | Privacy breach if Firestore rules are wrong | Only sync aggregated/category data |
| No Firestore security rules | Unauthorized access to user data | Implement per-user rules with `request.auth.uid` |
| Camera feed accessible to other apps | Privacy breach | Use CameraX with proper lifecycle binding |
| Logging sensitive data | Data leaks via logcat | Never log usage data, anonymize logs |

## UX Pitfalls

| Pitfall | User Impact | Better Approach |
|---------|-------------|-----------------|
| Dark analytics charts | Hard to read, feels depressing | Clean, minimal charts with accent colors |
| No empty states | Confusing when no data yet | Show "Tracking starts tomorrow" with setup tips |
| Too many tabs at bottom | Decision paralysis | 5 tabs max (current: Home, Coach, Insights, Exercises, Profile) |
| Jargon in UI | Users don't understand "BPM" or "EAR" | Use plain language: "Blinks per minute" |
| No offline state | App feels broken without network | Show offline indicator, use cached data |

## "Looks Done But Isn't" Checklist

- [ ] **Onboarding:** Often missing permission re-request on deny — verify graceful fallback when permissions are denied
- [ ] **Screen time alerts:** Often missing quiet hours — verify alerts don't fire during sleep
- [ ] **Blink detection:** Often missing camera permission check — verify app doesn't crash when camera is denied
- [ ] **Overlay:** Often missing battery optimization exemption — verify overlay survives Doze mode
- [ ] **Analytics:** Often missing timezone handling — verify daily stats align with user's timezone
- [ ] **AI recommendations:** Often missing rate limiting — verify no API spam on rapid screen opens

## Recovery Strategies

| Pitfall | Recovery Cost | Recovery Steps |
|---------|---------------|----------------|
| Wrong threshold defaults | LOW | Update defaults in remote config or app update |
| Notification fatigue | MEDIUM | Add notification preferences, cap daily count |
| Poor AI recommendations | MEDIUM | Improve prompts, add feedback loop, fallback to heuristics |
| Onboarding drop-off | HIGH | Redesign onboarding flow, A/B test permission order |
| Privacy backlash | HIGH | Add local-only mode, improve transparency |

## Pitfall-to-Phase Mapping

| Pitfall | Prevention Phase | Verification |
|---------|------------------|--------------|
| Screen time threshold tuning | Phase 1 (Onboarding) | User configures thresholds during setup |
| Blink detection accuracy | Phase 1 (Permission setup) | Opt-in with explanation |
| Notification fatigue | Phase 1 (UX) | Default to fewer alerts, preferences in onboarding |
| Overlay intrusiveness | Phase 1 (UX) | Minimal default state, snooze option |
| AI recommendation quality | Phase 2 (AI Enhancement) | Context-rich prompts, feedback mechanism |
| App categorization accuracy | Phase 1 (Onboarding) | User reviews categories during setup |
| Privacy and trust | Phase 1 (Onboarding) | Privacy transparency, local-first option |
| Onboarding drop-off | Phase 1 (UX) | 3-4 screen max, progressive permissions |

## Sources

- Android Developer Docs — UsageStatsManager, CameraX, VibrationEffect, WorkManager
- Digital wellbeing app reviews (Forest, Opal, one sec, StayFree)
- ML Kit Face Mesh documentation
- Firebase security best practices

---
*Pitfalls research for: Android digital wellbeing app*
*Researched: 2026-03-29*
