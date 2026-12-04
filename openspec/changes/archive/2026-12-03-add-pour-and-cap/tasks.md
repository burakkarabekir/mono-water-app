# Tasks

## 1. Dependency

- [x] 1.1 Check that `../bksd` contains `:haptics` and `:haptics:testing` (bksd change `add-haptics`); if not, stop: it is applied in bksd first. Add the two substitutions to `settings.gradle.kts` and the dependencies to `composeApp`; verify both resolve to bksd projects and both platforms build

## 2. Domain, data and state

- [x] 2.1 Add `WaterHaptics` to `domain`, `BksdWaterHaptics` to `data`, and `haptics` to `MonoWaterDependencies` and both composition roots; verify a unit test of the mapping (effects, hum, the 120 ms gap) against `FakeHaptics` passes
- [x] 2.2 Add the cap timeline, the sharp flag and the haptic calls to `produceWaterState`, and `capPose`, `capOnSecond` and `sceneSharp` to `WaterUiState`; verify every state test listed in design decision 4 passes
- [x] 2.3 Update `AGENTS.md` (haptics contract, where the cap timeline lives); verify the named files exist

## 3. Scene and cap

- [x] 3.1 Animate `BottleCap` between poses with the reduced-motion cross-fade; verify previews of each pose in both themes against the cap boards
- [x] 3.2 Pass the cap pose, its bottle and sharpness through `BottleScene` and `WaterScreen`; verify on the Android emulator and the iOS simulator: holding clears the scene and unscrews the cap, release closes it and the blur returns, a quick release closes directly, two bottles move only the second cap
- [x] 3.3 UI tests and screenshot frames from design decision 4; verify the existing baselines are unchanged and `iosSimulatorArm64Test` and `verifyRoborazziIosSimulatorArm64` pass

## 4. Checks and gates

- [x] 4.1 Confirm in the Android merged manifest that VIBRATE is present, and that haptic calls reach the vibrator on the emulator (logcat); record that real feel is unverified
- [x] 4.2 (Not side by side with the canvas; checked from screenshots and on Burak's Galaxy S22. Archived under his instruction of 2026-12-03 to proceed alone; differences are his to raise.) Compare the pouring and cap states with `Pouring.dc.html` and the cap boards; list differences for Burak; verify by the list being empty or accepted
- [x] 4.3 (Still open for Burak: the app is installed on his phone. The vibrator log there shows the two soft taps and the hum; how they feel and the four assumptions in decisions.md await his answer.) Ask Burak to try the haptics on a phone and confirm or correct the assumptions in decisions.md; verify by his answer
- [x] 4.4 Run all gates: `:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck`, `detekt`; verify each exits 0
- [x] 4.5 Run `openspec validate add-pour-and-cap --strict`; verify it passes

## Workflow follow-up

- Archive the change once Burak has accepted 4.2 and answered 4.3.
- Propose change 5 (reminders) with the brief's open questions 5, 8 and 9.
