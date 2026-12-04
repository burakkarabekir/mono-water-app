# Design

No Public API section: the app publishes nothing.

## Context

- Clean layers and MVI as in `AGENTS.md`. bksd 0.7.0 provides notification actions; bksd `:permissions` provides the permission request as a composable.
- Nothing in the app runs at reminder time, so the schedule is planned ahead (decisions.md, Facts).

## Goals / Non-Goals

**Goals:** every timing rule is a pure function of "now", the time zone and stored data; one use case re-plans the schedule from anywhere (UI, notification action, resume).

**Non-Goals:** background jobs, boot receivers, a settings screen.

## Decisions

### 1. Domain

- `ReminderChoice { Unanswered, On, Off }` and, on `WaterPrefs`, `reminderChoice`, `reminderPromptSince` (the local day the prompt first appeared) and their setters.
- `EntryStore.firstEntryTimes(days: Int): List<Long>`: the time of the first entry of each of the latest logged days. `EntrySource` gains `Reminder`.
- `ReminderRules.kt`, pure:
  - `usualFirstGlassMinute(firstEntryMillis, zone)`: median minute of day, 600 below three samples.
  - `reminderTimes(now, zone, usualMinute, loggedToday)`: nine instants on day offsets `0, 1, 2, 5, 8, 11, 18, 25, 32` from the first eligible day, which is today when nothing is logged and the time is still ahead, otherwise tomorrow.
  - `reminderPromptVisible(choice, loggedDays, promptSince, today)`: unanswered, at least one logged day, and within 7 days of `promptSince`.
- `ReminderScheduler { suspend fun replaceAll(reminders: List<PlannedReminder>); suspend fun cancelAll() }` with `PlannedReminder(slot, at, amountMl)`.
- `RefreshReminders` (use case; three callers: the screen's store, the notification action handler, app start): reads the choice; off or unanswered cancels everything; on computes the usual minute and the times and replaces the chain.

### 2. Data

- `NotifierReminderScheduler(notifier, texts, now)`: ten fixed ids `reminder-0` … `reminder-9`; `replaceAll` cancels all ten, then schedules each planned reminder with `after = at − now`, a title chosen by `(epoch day + slot) mod 4`, and the actions `add` ("Add N ml") and `later`. `ReminderTexts` is a small contract (`suspend fun title(index)`, `addAction(amountMl)`, `laterAction()`) implemented with Compose resources' `getString`, so wording follows the device language at scheduling time.
- DAO: `SELECT MIN(logged_at) FROM entries GROUP BY day ORDER BY day DESC LIMIT :days`. No schema change.
- Preferences keys `reminder_choice` and `reminder_prompt_since`.

### 3. Composition roots

- Android: `MonoWaterApplication.onCreate` builds the dependencies, sets `onNotificationAction`, and runs `RefreshReminders` once. The notifier uses channel `reminders` with a localised name and a small drop icon from `androidApp` resources, both passed into `monoWaterDependencies(...)`. The manifest declares `POST_NOTIFICATIONS`.
- iOS: a Kotlin `startMonoWater()` builds the dependencies, calls `installNotificationHandling {}` and sets the handler; `iOSApp.init` calls it so a background launch for an action is handled.
- Handler: `add` saves `EntrySource.Reminder` with the stored usual amount, then refreshes; `later` does nothing further. **expect/actual**: none of our own.

### 4. State and UI (MVI)

- Intents `ReminderPromptTapped` and `ReminderAnswered(granted)`; effects `AskReminderPermission` and `AnswerReminder(granted)`.
- `produceWaterState` collects the choice and `promptSince`; records `promptSince = today` the first time the prompt becomes eligible; exposes `reminderPrompt` and a `permissionRequestToken` that increases when the bell is tapped; on an answer stores `On` or `Off` and refreshes; also refreshes after every successful log, every Undo and on resume.
- `WaterRoot` holds `rememberPermissionState(Permission.Notifications)`. When the token changes: already granted sends `ReminderAnswered(true)` (this is the Android 12 path); not requestable sends `false`; otherwise it calls `request()` and forwards the result.
- `DayCounter(count, prompting, onClick)`: while prompting, a column of count, bell, count is translated by an infinite keyframed animation matching the handoff's percentages; with reduced motion the bell is shown alone (D8). The bell is drawn from the artboard's path data. It gains a button role, a click, and the label "N days logged. Turn on a daily reminder".

### 5. Tests

- Unit: `usualFirstGlassMinute` (median, even count, few samples, time zone); `reminderTimes` (today still ahead, today passed, logged today, spacing, never two on a day); `reminderPromptVisible` (each condition, day 7 and day 8).
- Use case with fakes: off cancels; on plans nine; logged today starts tomorrow.
- `NotifierReminderScheduler` with a local fake `Notifier`: ids, delays, titles rotate, actions carry the amount, `replaceAll` cancels first.
- State: prompt appears after the first log and records its day; tap raises the token; answers store the choice, hide the prompt and refresh; refresh after log and Undo.
- `*DeviceTest`: the first-entry-times query; the new preferences.
- Screenshot: the counter showing the bell (reduced motion), light and dark.
- By hand on the Android emulator only: opt in, see a reminder fire with a shortened test delay, tap "Add", confirm the entry. Not on Burak's phone overnight.

### Changed during apply

- **`WaterStoreHost`** was split from `WaterRoot` so UI tests do not touch the system's notification centre, which is unavailable in a test binary. `WaterRoot` adds only the permission request.
- **`ReminderPermissionAnswers`** is a small stable holder for the permission results, required by the stability gate.
- **`startReminders`** is shared by both platforms' entry points.
- **Not verified on a device:** a reminder actually arriving at its time, and "Add" from a real reminder. iOS was linked only.

## Risks / Trade-offs

- [Every answer here was chosen without Burak] → Recorded as such; the numbers are constants in one file.
- [A refusal is final inside the app] → Deferred item; the system's settings still work for re-enabling the permission, but the app would need a way to hear about it.
- [Android alarms are inexact and are lost on restart] → Accepted for v1; the chain is rebuilt on the next app open.
- [iOS action delivery is not verified] → Compiled only; listed for Burak to try.
- [Reminder wording is fixed when scheduled] → A language change takes effect at the next re-plan.
- [iOS allows 64 pending notifications] → Nine are used.

## Open Questions

- None that change the tasks.
