# Proposal

## Why

The brief's reminders "aim at consistency, not pressure". Without them the app depends on the person remembering to open it. This is step 5 of the brief's suggested order and gives working answers to open questions 5, 8 and 9 (decided by Claude overnight; see decisions.md).

## What Changes

- After the first entry ever, the day counter alternates between the count and a bell for up to 7 days. Tapping it opts in to reminders, asking for the system's notification permission where one exists.
- With reminders on, the app keeps a chain of local notifications scheduled: daily at the person's usual first-glass time, thinning out to every third day and then weekly, and replaced with a fresh daily chain whenever they log or open the app. A day that already has an entry gets none.
- The notification has a varying friendly title and two actions: "Add N ml" logs the usual amount in the background; "Later" dismisses it.
- New dependencies: bksd `:notifications` and `:permissions`. Android declares `POST_NOTIFICATIONS`.
- New English and Turkish strings.

## Capabilities

### New Capabilities

- `reminders`: opting in, when reminders are sent, what they say and what their actions do.

### Modified Capabilities

- `water-screen`: the Day counter appearance requirement gains the bell prompt.

## Impact

- `domain`: reminder rules, `ReminderScheduler`, `RefreshReminders` use case, reminder preferences, a new entry source. `data`: scheduler over bksd `Notifier`, a first-entry-times query (no schema change).
- `water`: two intents, prompt state, `DayCounter` bell loop and click; `WaterRoot` asks for the permission.
- Platform entry points set the notification action handler at process start; iOS gets a start call from `iOSApp`.
- Android manifest: `POST_NOTIFICATIONS`; a notification icon.
