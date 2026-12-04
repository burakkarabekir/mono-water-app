# Tasks

## 1. Dependencies

- [x] 1.1 In bksd, add `kotlinx-datetime` (current stable, version and source recorded) to the catalog through change `add-datetime-catalog-entry` (`skip_specs: true`), run bksd's gates, archive and commit there; verify `./gradlew help` passes in bksd
- [x] 1.2 Add the four substitutions to `settings.gradle.kts` and the dependencies and `room` convention to `composeApp`; verify `./gradlew :composeApp:dependencies` shows `bksd-foundation`, `bksd-state`, `bksd-store-db` and `bksd-store-prefs` resolved to bksd projects and both platforms still build
- [x] 1.3 Read AppState's current Transform API reference and record the version and what `screenState`'s composable may contain in a note in this change folder; verify by a spike test in which a `LaunchedEffect` delay inside `screenState` advances with the test dispatcher. If it cannot, stop and ask (design, decision 4)

## 2. Data

- [x] 2.1 Add `Entry`, `EntrySource`, `EntryStore`, the day computation and `formatAmount`; verify unit tests for 23:59, 00:00 and 00:30 in two time zones and for formatting pass
- [x] 2.2 Add `MonoWaterDatabase` (version 1, `entries`) and `RoomEntryStore`; verify the schema file appears under `composeApp/schemas/` and `*DeviceTest`s for add, remove and reopen pass on the iOS simulator
- [x] 2.3 Add `WaterPrefs` and `DataStoreWaterPrefs`; verify a `*DeviceTest` round trip and that a stored 275 reads back as a valid step
- [x] 2.4 Add `MonoWaterDependencies`, build it in an Android `Application` class and on iOS, and pass it to `App`; verify both apps start

## 3. State

- [x] 3.1 Add `OrbEvent`, `OrbGesture` and the pure reducer; verify unit tests cover tap, small movement, drag steps and limits, drag never pouring, pour ignoring movement, release at 0, cancel, arrows and their limits
- [x] 3.2 Add `WaterFeedback`, extend `WaterUiState`, and implement `waterScreenState` with the hold, pour and feedback timers; verify state tests with fakes: pour after 380 ms, 10 ml per 40 ms, stop at 500, feedback cleared at 4 s, Undo at 3.99 s removes the right entry, save failure, hint seen written once, amount persisted, and the hint's come-and-go loop (visible 6 s, hidden 14 s, hidden on touch, gone once seen)
- [x] 3.3 Document in `AGENTS.md` how screen state is produced and where the gesture rules live; verify the described files exist

## 4. Controls and wiring

- [x] 4.1 Add `Modifier.orbGestures` and make `Orb`, `OrbArrow` and `HintRing` take events, modes and animations as in design decision 5; verify previews for rest, dragging and pouring in both themes
- [x] 4.2 Rework `FeedbackLine` with its five contents, Undo button and fades; add the strings in both languages; verify previews of each content
- [x] 4.3 Wire `WaterRoot(dependencies)` and `WaterScreen(state, onEvent)`; verify on the Android emulator and the iOS simulator: tap, swipe, arrows, hold and Undo behave as specified, the amount survives a restart, the hint comes and goes while idle, and it does not return after the first interaction
- [x] 4.4 UI tests with fake stores for tap, swipe, hold, arrows, Undo and the Turkish feedback text; replace the "touching changes nothing" test; verify `iosSimulatorArm64Test` passes
- [x] 4.5 Add screenshot frames for dragging, pouring and "Added 250 ml" in light and dark; verify the existing baselines are unchanged and `verifyRoborazziIosSimulatorArm64` passes on a second run

## 5. Checks and gates

- [x] 5.1 (Archived on Burak's word on 2026-12-03; compared by reading values, not side by side.) Compare the dragging, pouring and added states with `Swiping.dc.html`, `Pouring.dc.html` and `Partway.dc.html`; list differences for Burak; verify by the list being empty or accepted
- [x] 5.2 (Not tuned: 6 s visible, 14 s hidden, 300 ms fades remain first guesses.) Tune the hint's visible and hidden times with Burak on device; verify by his acceptance
- [x] 5.3 (Not verified: needs a real device.) Check that a fast drag tracks the finger on both platforms (design, Risks); report the result
- [x] 5.4 Run all gates: `:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck`, `detekt`; verify each exits 0
- [x] 5.5 Run `openspec validate add-logging --strict`; verify it passes

## Workflow follow-up

- Archive the change once Burak has accepted 5.1.
- Propose change 3 (day and blur) with the brief's open questions 2 and 13.
