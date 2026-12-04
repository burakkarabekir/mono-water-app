# Decisions: add-reminders

Decided by Claude on 2026-12-03 under Burak's instruction that night: "keep working on the plan and finalize the app ... do it yourself if everything is clear". Burak has not reviewed these. The brief's open questions 5, 8 and 9 were his to answer; the answers below are the brief's own safe option or first guesses, and each is his to change.

## Summary

The app can remind the person to drink, gently: at most one notification a day around their usual first-glass time, none on a day they already logged, and fewer when reminders go unanswered. They opt in on the day counter, which alternates with a bell after the first entry. The notification offers "Add N ml", which logs without opening the app, and "Later".

## Decisions

### D1 - Notification form (brief open question 5)
- **Question**: Standard system notification now, or the custom expanded card?
- **Decision**: A standard system notification with the title line and the two actions. The custom card stays a later change.
- **Alternatives**: Build the custom card now (needs an iOS extension target; static only on Android).
- **Why**: The handoff itself calls this "the safe v1".
- **Depends on**: -

### D2 - How long the bell prompt shows (brief open question 8)
- **Question**: How long does the count-and-bell loop keep showing if it is never tapped?
- **Decision**: For 7 days from the day it first appears, then it stops for good and reminders stay off.
- **Alternatives**: Until answered, however long; one day.
- **Why**: A first guess: long enough to be noticed, not a permanent nag.
- **Depends on**: -

### D3 - Back-off (brief open question 9)
- **Question**: How many unanswered reminders before slowing down, and how far?
- **Decision**: Three daily reminders, then three at three-day intervals, then weekly. Any log, or opening the app, starts again at daily.
- **Alternatives**: Other counts.
- **Why**: A first guess that follows "fewer when ignored, never more".
- **Depends on**: -

### D4 - Usual time
- **Question**: When is "around the time the user usually logs their first glass"?
- **Decision**: The median time of day of the first entry over the last 14 logged days; 10:00 until there are three such days.
- **Alternatives**: The mean; the earliest.
- **Why**: A median ignores one unusual morning.
- **Depends on**: -

### D5 - "Later"
- **Question**: What does "Later" do?
- **Decision**: It dismisses the notification. Nothing more is sent that day.
- **Alternatives**: Remind again in two hours.
- **Why**: "At most one a day" is a decided rule in the brief.
- **Depends on**: -

### D6 - Opting in
- **Question**: What counts as saying yes?
- **Decision**: Tapping the bell. Where the system needs a permission (Android 13+, iOS) the tap asks for it and the answer decides; on Android 12 and below, where no permission exists, the tap itself turns reminders on. Whatever the answer, the prompt never shows again and the app never asks twice.
- **Alternatives**: Turning reminders on by default where no permission is needed.
- **Why**: The brief: the permission is asked on the day counter, never at launch, and never with pressure.
- **Depends on**: -

### D7 - Wording
- **Question**: Which lines?
- **Decision**: Four rotating titles. English: "A glass of water?", "Time for some water?", "Water break?", "How about a glass of water?". Turkish (Claude's wording, for Burak to check): "Bir bardak su?", "Su içme zamanı?", "Su molası?", "Bir bardak suya ne dersin?". Actions: "Add %d ml" / "%d ml ekle", "Later" / "Sonra". Android channel name: "Reminders" / "Hatırlatmalar".
- **Alternatives**: -
- **Why**: The brief asks for short friendly lines that vary.
- **Depends on**: -

### D8 - Reduced motion for the bell
- **Question**: What does the prompt do with reduce motion on?
- **Decision**: The counter shows the bell steadily instead of sliding between count and bell.
- **Alternatives**: A cross-fade loop.
- **Why**: Simplest calm version; the prompt stays visible, as the handoff asks.
- **Depends on**: -

### Confirmed from the brief (not asked again)

- At most one notification a day; skipped if the person has already logged that day; fewer when ignored, never more.
- "Add N ml" logs the usual amount without opening the app; the next launch shows the updated blur and counter.
- The prompt appears after the first entry ever, on the day counter, never as a sheet and never at launch.
- No AI model; the timing is arithmetic on the phone. Nothing leaves the phone.

## Facts

- bksd 0.7.0 `:notifications` offers `Notifier.show / schedule(after) / cancel(id)`, `LocalNotification(..., actions)` and `onNotificationAction(handler)`; scheduling is inexact on Android and lost on reboot - source: `../bksd/notifications/`, `../bksd/CHANGELOG.md`
- bksd `:permissions` offers `rememberPermissionState(Permission.Notifications, onResult)`; on Android below 13 notifications map from the system's enabled state - source: `../bksd/permissions/`, `../bksd/AGENTS.md`
- A local app cannot run code at a scheduled time without background work, so "fewer when ignored" is done by scheduling the whole thinning chain ahead and replacing it whenever the person logs or opens the app - source: design decision
- The counter's loop: three 42 cells (count, bell, count) sliding up; 10 s; keyframes 0 to 42% at 0, 47 to 92% at −42, 97 to 100% at −84; bell is a 20 icon with 2 stroke - source: `docs/monowater-design-handoff.md`, Day counter; `Empty-Day.dc.html` lines 17 and 64 to 69

## Out of scope

- The custom notification card (D1).
- A settings screen or any way to turn reminders on later inside the app; the system's notification settings remain.
- Restoring the schedule after a phone restart before the app is next opened.

## Deferred

- Burak's review of D1 to D8, and of the Turkish wording - settle before: release
- Whether reminders should be recoverable after a "no" (there is no settings screen) - settle before: release
- Brief open question 11 - settle before: change 7, release

## Review

The user reviewed D1–D8 on 2026-12-03 and confirmed them as they stand.
