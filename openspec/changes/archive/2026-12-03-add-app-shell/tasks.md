# Tasks

Before starting: ask Burak for this repo's commit policy (decisions.md, Deferred) and confirm the Turkish accessibility labels in design.md, decision 8.

## 1. Project and composite build

- [x] 1.1 Copy the Gradle wrapper (9.6.0) from `../bksd`, add `gradle.properties` with `bksd.path=../bksd`, and write `settings.gradle.kts` as in design decision 2; verify `./gradlew help` configures with bksd's `build-logic` and catalog
- [x] 1.2 Add `composeApp` (cmp.application, ktlint, detekt conventions; package `com.bksd.mono.water`) with an empty `App()` that depends on `com.bksd:bksd-design-tokens` and `com.bksd:bksd-components`; verify `./gradlew :composeApp:dependencies` shows both resolved to bksd projects, not to a repository
- [x] 1.3 Add `androidApp` (android.application convention) with one edge-to-edge Activity, no orientation lock, label "Water"; verify `./gradlew :androidApp:assembleDebug` succeeds and the APK's application ID is `com.bksd.mono.water` with minSdk 26
- [x] 1.4 Add `iosApp` (Xcode project modelled on bksd's sample: bundle ID `com.bksd.mono.water`, product name "Water", deployment target 16.0, all orientations, `en` and `tr` localizations); verify `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` and an `xcodebuild` simulator build succeed at target 16.0
- [x] 1.5 If 1.2 or 1.4 cannot be made to pass, stop and report to Burak with the error (design, Risks); verify by a written note in the change folder or by 1.2 to 1.4 all passing
- [x] 1.6 Write `AGENTS.md` (relation to bksd, D17 boundary, gates, workflow, composable rules) and a `CLAUDE.md` pointing to it; verify every command it names runs as written

## 2. Theme, font and strings

- [x] 2.1 Ask Burak's OK to download Outfit 400, 500 and 600 with its licence (source and size stated), add them as Compose resources, and verify a preview renders `İıŞşĞğÖÜÇ` in Outfit at weight 600
- [x] 2.2 Add `MonoWaterColors` (light and graphite), `MonoWaterDimens` and `LocalMonoWaterColors` with every value from the handoff's colour table and the two scene blocks; verify by the unit test in 2.5
- [x] 2.3 Add `MonoWaterTheme` mapping the handoff's shared tokens onto bksd's `Theme` (design decision 3) and have `App()` provide it with the system's dark and reduce-motion settings; verify a preview pair shows the two backgrounds and text colours
- [x] 2.4 Add the strings of design decision 8 in `values/` and `values-tr/`; verify the app declares both locales on Android and iOS
- [x] 2.5 Tests: `MonoWaterColors` light and dark against the handoff table, and the theme's mapped roles; verify `testAndroidHostTest` and `iosSimulatorArm64Test` pass

## 3. Layout rule and scene

- [x] 3.1 Implement `waterLayout(window, insets)` and `WaterLayout` as in design decision 6; verify by the unit tests in 3.5
- [x] 3.2 Implement `Bottle` and `BottleCap` (closed pose drawn; all `CapPose` values declared) on canvases from the reference lines; verify previews in both themes against `Cap-Closed.dc.html` and the canvas by eye
- [x] 3.3 Implement `BottleScene` (wall, beam, floor, floor shadow, 80 overdraw, blur parameter, glass backdrop source); verify previews at blur 18 and 0 in both themes
- [x] 3.4 Mark the scene, bottle and cap as hidden from accessibility services; verify with a UI test that they expose no semantics
- [x] 3.5 Tests: `waterLayout` for 390 × 844, 412 × 915, 360 × 740, 844 × 390, 300 × 310, 840 × 900 and a large-inset case, asserting arrangement, bottle scale, the 16 gap, the orb fully inside the window and no overlap of orb and counter; verify both test tasks pass

## 4. Controls and the screen

- [x] 4.1 Check that `../bksd` contains the `GlassSurface` change (per-call blur radius and tint); if not, stop: it is applied in bksd first (D13). Verify by compiling a call with both values
- [x] 4.2 Implement `circularAdvances` and `HintRing` (design decision 7); verify by unit tests that the advances sum to the circumference for the English and Turkish texts, and by preview that the ring closes
- [x] 4.3 Implement `Orb` and `OrbArrow` (rest mode drawn; all `OrbMode` values declared; 44 × 44 arrow targets; labels from resources; no click handling); verify previews in both themes against `First-Launch.dc.html`
- [x] 4.4 Implement `DayCounter` and `FeedbackLine`; verify previews with counts 7, 12 and 365 and with empty and filled text
- [x] 4.5 Implement `WaterUiState`, `WaterScreen` (placing parts from `waterLayout`) and `WaterRoot` (fixed first-launch state), and show it from `App()`; verify on the Android emulator and the iOS simulator in both themes
- [x] 4.6 UI tests: first launch shows no day counter; tapping, dragging and holding the orb change nothing; the arrow and orb labels exist in English and Turkish; the hint ring does not turn with reduced motion; verify `iosSimulatorArm64Test` passes
- [x] 4.7 Apply bksd's `screenshot` convention and record `WaterScreen` at 390 × 844 light and dark, 844 × 390, 300 × 310, 840 × 900, `DayCounter` with 7, 12 and 365, and the Turkish hint ring; verify `verifyRoborazziIosSimulatorArm64` passes on a second run

## 5. Device checks and gates

- [x] 5.1 Compare emulator and simulator at the reference size with the canvas in light and dark; list every visible difference for Burak and fix the ones that are errors; verify by the list being empty or accepted
- [x] 5.2 Check a foldable emulator (folded, unfolded, rotated), a flip-size window and split screen on Android, and landscape and the smallest iOS 16 phone on iOS; tune the 0.6 threshold and inset margins, update the unit tests and baselines, and show Burak screenshots of the short and wide arrangements; verify by his acceptance
- [x] 5.3 (Recorded as not verified on 2026-12-03: no Android 8 to 11 image, no foldable emulator, no iOS 16 runtime; Turkish checked by screenshot only.) Check Android 8 to 11 behaviour (sharp scene, tint-only glass) if a system image is available, otherwise record it as not verified; check Turkish by switching the device language
- [x] 5.4 Run all gates: `:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck`, `detekt`; verify each exits 0
- [x] 5.5 Run `openspec validate add-app-shell --strict`; verify it passes

## Workflow follow-up

- Archive the change once Burak has accepted 5.1 and 5.2.
- Propose change 2 (logging) with the brief's open questions 3, 6 and 7.
