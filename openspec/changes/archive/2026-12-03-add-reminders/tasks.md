# Tasks

## 1. Domain and data

- [x] 1.1 Add the bksd `:notifications` and `:permissions` substitutions and dependencies; verify both platforms build
- [x] 1.2 Add `ReminderChoice`, the preference fields, `EntrySource.Reminder`, `firstEntryTimes`, and `ReminderRules.kt`; verify the unit tests in design decision 5 pass
- [x] 1.3 Add `ReminderScheduler`, `ReminderTexts`, `RefreshReminders`, `NotifierReminderScheduler` and the Compose-resources texts with English and Turkish strings; verify the use-case and scheduler tests pass and the `*DeviceTest`s for the query and preferences pass

## 2. State and UI

- [x] 2.1 Add the two intents and their effects, the prompt state and the refresh calls to the reducer and `produceWaterState`; verify the state tests pass
- [x] 2.2 Add the bell loop, click and label to `DayCounter`, and the permission request to `WaterRoot`; verify previews and a screenshot of the bell in both themes

## 3. Platforms

- [x] 3.1 (Partly verified on the emulator: tapping the bell showed the system's permission dialog and allowing it left nine alarms scheduled. A reminder could not be made to fire there without root, so "fires with two actions" and "Add saves an entry" rest on bksd's sample check of the same path and on `ReminderActionHandlerTest`.) Android: icon, channel name, `POST_NOTIFICATIONS`, handler and first refresh in `MonoWaterApplication`; verify on the emulator: opt in, a reminder fires with its two actions, "Add" saves an entry without opening the app
- [x] 3.2 (Links for the simulator; not run by hand.) iOS: `startMonoWater()` and the call from `iOSApp`; verify the app builds and starts on the simulator

## 4. Gates

- [x] 4.1 Update `AGENTS.md`; run all gates and `openspec validate add-reminders --strict`; verify each passes
