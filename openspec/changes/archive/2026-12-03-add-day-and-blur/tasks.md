# Tasks

## 1. Domain and data

- [x] 1.1 Add `sceneFor`, `bubbling`, the blur constants (removing `MonoWaterDimens.sceneBlurEmpty`) and the next-midnight function to `domain`; verify unit tests for every total and zone listed in design decision 6 pass
- [x] 1.2 Extend `EntryStore` with `totalForDay` and `loggedDayCount`, add the two DAO queries and `ClockTodaySource`, and add `todaySource` to `MonoWaterDependencies`; verify the exported schema is unchanged and `*DeviceTest`s for both queries (insert, delete, gap day) pass on the iOS simulator
- [x] 1.3 Extend `FakeEntryStore` and add `FakeTodaySource`; verify the existing state tests still pass

## 2. State

- [x] 2.1 Extend `WaterUiState` (`scene`, `dayCount`, `glowToken`, `bubbles`) and `produceWaterState` as in design decision 3; verify the state tests listed in decision 6 pass, including two immediate taps and a day change
- [x] 2.2 Update `AGENTS.md`'s architecture section for the read contracts; verify the named files exist

## 3. Layout and scene

- [x] 3.1 Make `waterLayout` return placements for one or two bottles; verify unit tests for two bottles in tall, short and wide windows and that single-bottle results are unchanged
- [x] 3.2 Split `BottleScene` into a room layer and per-bottle layers with animated blur, position, scale and alpha, with the reduced-motion cross-fade; verify previews at 0, 750, 2,000, 2,500 and 4,000 ml in both themes
- [x] 3.3 Add bubbles and the surface ripple to `Bottle`, driven by a burst token; verify a preview that replays them and a UI test that reduced motion draws none

## 4. Controls and wiring

- [x] 4.1 Add the first-glass glow modifier and use it in `Orb` and `DayCounter`; verify previews at the glow's peak against `First-Glass.dc.html` and `First-Glass-Dark.dc.html`
- [x] 4.2 Wire the new state through `WaterScreen` and re-key the day on resume in `WaterRoot`; verify on the Android emulator and the iOS simulator: blur clears with logs, Undo restores it, the counter appears and glows, the second bottle arrives past 2 litres and leaves on Undo, bubbles play from 2 litres
- [x] 4.3 UI tests from design decision 6; verify `iosSimulatorArm64Test` passes
- [x] 4.4 Screenshot frames from design decision 6; verify the existing baselines are unchanged and `verifyRoborazziIosSimulatorArm64` passes on a second run

## 5. Checks and gates

- [x] 5.1 (Accepted by Burak on 2026-12-03 from the screenshots; compared by reading values, not side by side.) Compare `Partway`, `Busy-Day`, `First-Glass` and `Beyond-2L` states with the new screenshots; list differences for Burak; verify by the list being empty or accepted
- [x] 5.2 (Accepted by Burak on 2026-12-03 from screenshots; timings not tuned on a device.) Show Burak the glow, the bubbles and the two-bottle short and wide layouts on device or in recordings and tune D3; verify by his acceptance
- [x] 5.3 (Not measured; smooth by eye on the emulator only.) Check frame pacing while the blur and the second bottle animate on the emulator; report the result
- [x] 5.4 Run all gates: `:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck`, `detekt`; verify each exits 0
- [x] 5.5 Run `openspec validate add-day-and-blur --strict`; verify it passes

## Workflow follow-up

- Archive the change once Burak has accepted 5.1 and 5.2.
- Propose change 4 (pour and cap).
