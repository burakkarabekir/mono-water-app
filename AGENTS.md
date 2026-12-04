# mono-water-app

The water app, MonoWater (repo `mono-water-app`, package `com.bksd.mono.water`; "Mono" is the family prefix): one screen, Android and iOS, Compose Multiplatform, built on the bksd SDKs. This file is the project's system prompt.

- Brief: `docs/monowater-v1-brief.md`. Design spec: `docs/monowater-design-handoff.md`. Reference artboards: `docs/monowater-design/reference/` (reference only, never shipped).
- When the spec and a reference file disagree, the reference file wins. Behaviour neither covers is asked, not invented.

## Relation to bksd

- bksd is a sibling checkout, found through `bksdPath` in `gradle.properties` (default `../bksd`). `settings.gradle.kts` includes it as a composite build, substitutes `com.bksd:bksd-*` coordinates with its projects, and takes bksd's convention plugins and version catalog. The app cannot build without that checkout.
- The catalog is bksd's, with the app's ID and version overridden in `settings.gradle.kts`. Add a dependency only if bksd's catalog has it, and ask first.
- Code may be added to bksd when it would be shared across apps. bksd never depends on this app. A bksd change is planned and applied in bksd's own OpenSpec, never from here.
- `build-logic/convention/compose-stability.conf` is a copy of bksd's file: bksd's stability check looks for it under the root project. Keep the two the same.
- Each SDK the app uses needs one `substitute(...)` line in `settings.gradle.kts`.

## Layout

```
composeApp/   shared code, package com.bksd.mono.water (framework: ComposeApp)
androidApp/   Activity and manifest, application ID com.bksd.mono.water, the same as the Kotlin package; Gradle project `:androidApp`, matching `iosApp`
iosApp/       Xcode project, scheme iosApp, deployment target 16.0
```

Minimum versions: Android 8 (API 26), iOS 16. Languages: English and Turkish. Theme follows the system; the dark theme is graphite.

## Architecture

Burak's standard for every app and for bksd: Clean architecture, DRY, SOLID, and MVI for mobile UI where AppState allows it.

```
domain/   rules and contracts: EntrySource, EntryStore (write and read), WaterPrefs, TodaySource, WaterHaptics, ReminderScheduler, the `RefreshReminders` use case, reminder rules (`ReminderRules.kt`), amount rules, local day, and the day-progress rules (`sceneFor`, `bubblingBottles`). No Room, DataStore or Compose.
data/     implementations of domain contracts: Room database, RoomEntryStore, DataStoreWaterPrefs, ClockTodaySource, BksdWaterHaptics (over bksd `:haptics`), NotifierReminderScheduler and ReminderActionHandler (over bksd `:notifications`), ResourceReminderTexts.
water/    presentation, MVI: WaterIntent -> reduceOrb (pure) -> WaterUiState; controls draw from state and send intents.
theme/    design values.
MonoWaterDependencies (+ .android / .ios)   the composition root; the only place that names data classes.
```

- Dependencies point inward: `water` and `data` depend on `domain`; `domain` depends on neither.
- MVI on AppState: `WaterRoot` creates the screen state with bksd `screenState` (AppState Transform). `produceWaterState` is the store: it collects intents, runs `reduceOrb`, performs the effects (save, undo, remember) and owns the timers (hold, pour, feedback, hint) as `LaunchedEffect`s. Gesture rules live only in `OrbReducer.kt`; `Modifier.orbGestures` only translates pointers into intents. No ViewModel.
- Everything the scene shows derives from two observed numbers, today's total and the count of logged days, so Undo and day changes need no special cases. Composables receive plain values, not domain objects (the stability gate rejects them).
- The cap's timeline (raised, off, seated, how long the scene stays sharp) and every haptic call are decided in `produceWaterState`; `BottleCap` only animates towards the pose it is given. The four cap timings sit beside the gesture constants in `OrbReducer.kt`.
- bksd's `-testing` artifacts work from this composite build (fixed in bksd on 2026-12-03); each needs its own `substitute(...)` line. Domain contracts are faked locally in `commonTest/.../domain`.
- Total scale: `scaleFor(totalMl)` in `domain` says which bottle carries the scale and where the marker sits. `produceWaterState` shows it while the bottle is held (`BottleButton`) and for 2 seconds after each successful add; while it shows, `sceneSharp` is true. `TotalScale` is drawn inside `BottleScene` at the carrying bottle's animated placement. Board: `docs/monowater-design/reference-scale/`.
- Water: `drawWavyWater` (`WavyWater.kt`) draws the wavy surface for both the orb (`OrbWater`, which also rocks and sloshes) and the bottle. The bottle's level is `fillFor(state.fillMl)`; `fillMl` is today's total plus what is being saved or poured. The scale's marker and the water surface share one mapping (0 at the bottle's floor, 2 L at 72 below the body's top), so change them together.
- Scene blur: every blurred piece goes through `Blurred`. Where the system blurs (`LocalNativeBlur`, Android 12+, iOS) it is `Modifier.blur`; on Android 8 to 11 the piece is drawn sharp and at low resolution (`LowResolution`) and cross-faded. The iOS test renderer cannot show the low-resolution copy; check it on the `MonoWater_API30` emulator.
- Half-folded phones: `rememberTabletopFold` (Android, Jetpack WindowManager; null on iOS) gives the hinge's band when a phone is half open with the hinge across the screen, and `waterLayout` then uses the `Tabletop` arrangement. The `MonoWater_Fold` emulator always reports the hinge as flat; to check, lock landscape (`wm user-rotation lock 1`) and run `settings put global display_features "hinge-[884,0,885,2208]-half-opened"`.
- Reminders: nothing runs at reminder time, so `RefreshReminders` plans a thinning chain of nine notifications ahead and is called again on every log, Undo, resume, opt-in and notification action. `startReminders(dependencies)` sets the notification action handler at process start on both platforms. `WaterRoot` owns the system permission request; `WaterStoreHost` is the testable part below it. All reminder numbers are constants in `ReminderRules.kt`. They were chosen by Claude on 2026-12-03 without Burak's review.
- Reset stop: the amount value 0 (`RESET_STOP_ML`) exists only while today has entries; a tap there removes today's entries (`EntryStore.removeDay`, undone with `restore`). It is never persisted as the usual amount. Design files: `docs/monowater-design/reference-reset/`.
- Use-case classes are added when a rule is shared by two callers; a single call to a domain contract stays a call.
- Room tests are `*DeviceTest` in `iosTest` (no native SQLite on the Android host JVM).

## Code rules

- No code comments.
- Every `@Composable` in its own file with its own `@Preview`. A stateful `XxxRoot` has no preview; the stateless `XxxScreen` has one.
- Every composable parameter is inferred stable (`checkComposeStability`).
- Values from the design live in `theme/` (`MonoWaterColors`, `MonoWaterDimens`, the bksd `Theme`); composables hardcode none.
- Strings are Compose resources in `values/` and `values-tr/`.

## Commands and gates

| Command                                                     | What it does                                    |
|-------------------------------------------------------------|-------------------------------------------------|
| `./gradlew :androidApp:assembleDebug`                       | Build the Android app                           |
| `./gradlew testAndroidHostTest`                             | Tests on the host JVM (`*UiTest` excluded)      |
| `./gradlew iosSimulatorArm64Test`                           | Tests on the iOS simulator, including `*UiTest` |
| `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` | Link the iOS framework                          |
| `./gradlew checkComposeStability`                           | Fail on an unstable composable parameter        |
| `./gradlew ktlintCheck` / `ktlintFormat`                    | Check or fix formatting                         |
| `./gradlew detekt`                                          | Static analysis                                 |

All of these must pass before a commit. `verifyRoborazziIosSimulatorArm64` is a gate too; re-record a deliberate change with `recordRoborazziIosSimulatorArm64`.

## Workflow

- Every change goes through OpenSpec with the `careful-planning` schema: decisions, proposal, specs, design, tasks. Archiving is part of done.
- Work happens on `develop`. `main` only receives version tags.
- Commit on `develop` after the gates pass. Never push; Burak pushes.

## Release

- The version is `version` in `gradle.properties` and must equal `MARKETING_VERSION` in `iosApp/Configuration/Config.xcconfig`; the Android version code is derived (0.1.0 is 100). The application ID is `appId` in `gradle.properties` and `PRODUCT_BUNDLE_IDENTIFIER` in `Config.xcconfig`.
- `bksd.ref` names the bksd commit CI builds against. Update it when the app needs a newer bksd, and only to a pushed commit.
- CI (`.github/workflows/ci.yml`) runs the Android checks and the iOS tests and link on every push. It does not compare screenshots: GitHub's macOS image has an older Xcode and simulator than the Mac the baselines were recorded on, so every comparison fails there. `verifyRoborazziIosSimulatorArm64` stays a local gate.
- A `v*` tag on `main` runs `.github/workflows/android-release.yml` (signed AAB, Play internal draft) and Xcode Cloud (`iosApp/ci_scripts/ci_post_clone.sh`). Signing reads an untracked `keystore.properties`; never commit a keystore or a password.
- The app has no `INTERNET` permission and collects nothing. Adding a crash reporter, analytics or any network call means changing `docs/release/privacy-policy.md` and `privacy-labels.md` in the same change.
- Steps, including what only Burak can do: `docs/release/checklist.md`. The icon is generated by `docs/app-icon/make_icon.py`.
