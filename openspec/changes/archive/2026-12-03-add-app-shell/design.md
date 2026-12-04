# Design

No Public API section: the app publishes nothing. What it needs from bksd's public API is listed under "Needed from bksd".

## Context

- The repo holds only `docs/`, `openspec/` and the copied skills. bksd sits beside it at `../bksd` (0.5.0, not published remotely).
- bksd's convention plugins take the application ID, SDK levels and version from the applying build's `libs` catalog, and its artifacts are named `bksd-<path>` while its projects are named by path (decisions.md, Facts).
- Values, sizes and timings come from `docs/monowater-design-handoff.md` and the reference files. This document does not repeat them; it says where each lands in code.
- Burak's composable rules apply: one composable per file with its own preview, a stateful `XxxRoot` without preview and a stateless `XxxScreen` with one, every composable parameter inferred stable, no code comments.

## Goals / Non-Goals

**Goals:**
- A build that proves the composite-build route to bksd on both platforms before any UI is written.
- The first-launch screen matching the artboards at 390 × 844, in light and dark, English and Turkish.
- A layout rule that covers tall, short and wide windows from one function.
- Parts shaped so later changes add state, not structure: each takes its values as parameters.

**Non-Goals:**
- Any state holder, storage or navigation. `:state`, `:store:*` and `:navigation` arrive with the changes that need them.
- Reacting to input.
- Pixel matching beyond the reference frame; other sizes are checked by eye and by layout tests.

## Decisions

### 1. Project layout

```
settings.gradle.kts      composite build, catalog, modules
build.gradle.kts         plugin aliases only
gradle.properties        bksd.path=../bksd
composeApp/              shared code, package com.bksd.mono.water (cmp.application convention)
androidApp/              Activity and manifest (android.application convention)
iosApp/                  Xcode project, SwiftUI entry, deployment target 16.0
AGENTS.md
```

The same three-part shape as bksd's sample, so bksd's conventions apply unchanged. The Gradle wrapper is copied from bksd (9.6.0).

### 2. Composite build

`settings.gradle.kts`:

- `pluginManagement { includeBuild("$bksd/build-logic") }` gives the app bksd's convention plugins.
- `includeBuild(bksd)` with `dependencySubstitution`, one line per SDK the app uses: `substitute(module("com.bksd:bksd-components")).using(project(":components"))`, likewise `bksd-design-tokens`. The app declares ordinary coordinates (`com.bksd:bksd-components`), so moving to a published bksd later changes no build script.
- `versionCatalogs { create("libs") { from(files("$bksd/gradle/libs.versions.toml")); version("projectApplicationId", "com.bksd.mono.water"); version("projectVersionCode", "1"); version("projectVersionName", "0.1.0") } }`. minSdk 26 and SDK 37 are inherited.
- `bksd` is the `bksd.path` Gradle property, default `../bksd`.

Alternative considered: a git submodule. Rejected; D2 fixes a sibling checkout.

This is the riskiest part, so task group 1 does only this and stops if it fails (see Risks).

### 3. Theme

`MonoWaterTheme` builds a bksd `Theme(light, dark)` by copying `baselineTheme` and replacing:

| bksd role | Handoff token |
|---|---|
| background | `color.background` |
| primary text role | `color.text` |
| secondary text role | `color.textSecondary` |
| accent role / on-accent role | `color.accent` / `color.onAccent` |
| type slots | Outfit; the slots nearest `type.amount`, `type.unit`, `type.counter`, `type.feedback` are set to those sizes |

The exact role and slot names are read from `:design-tokens` when writing the code. Everything the bksd contract has no role for lives in `MonoWaterColors` (two immutable instances, light and graphite: counter, orb, scene, bottle, cap, glow) and `MonoWaterDimens`, provided by a `LocalMonoWaterColors` composition local next to `ProvideTheme`. `App()` calls `ProvideTheme(theme, useDark = isSystemInDarkTheme(), reduceMotion = systemReduceMotion())`.

Outfit: weights 400, 500 and 600 as Compose resources in `composeApp`, with the licence file beside them. Glyph coverage for Turkish (İ, ı, Ş, ş, Ğ, ğ, Ö, Ü, Ç) is checked when the files arrive.

### 4. Needed from bksd

`GlassSurface` must let one call set its blur radius and tint (orb: 20, `orb.glassFill`; counter: 14, `counter.fill`), keeping theme values as defaults. The bksd change `glass-surface-overrides` settles it: `GlassSurface(..., glass: GlassTokens = Tokens.glass)`, called with `rim = false` and the app's own 1dp border. The design's saturation of 1.3 is left out there (Haze 1.7.2 has no such setting), so the glass is slightly less vivid than the artboard; it is revisited only if the difference shows on device.

The scene registers itself as the glass backdrop with bksd's existing `rememberGlassBackdropState()` and `Modifier.glassBackdrop(state)`.

### 5. Composables

One file each, under `com.bksd.mono.water.water`:

| Composable | Parameters | Notes |
|---|---|---|
| `WaterRoot` | - | Holds the fixed first-launch `WaterUiState`; no preview. |
| `WaterScreen` | `state: WaterUiState` | `BoxWithConstraints`; computes the layout (decision 6) and places the parts. |
| `BottleScene` | `blur: Dp`, `bottle: BottlePlacement`, `floorY: Dp` | Wall, beam, floor on a canvas drawn 80 larger than the window on every side, then `Modifier.blur`. |
| `Bottle` | `capPose: CapPose` | Canvas of 220 × 500; water, highlights, bubbles, neck, mouth. |
| `BottleCap` | `pose: CapPose` | Own layer above the bottle; only `Closed` is used now. |
| `Orb` | `amountMl: Int`, `showHint: Boolean`, `mode: OrbMode` | Ring, band, `GlassSurface` inner circle, water, shine, amount, arrows. Only `Rest` is used now. |
| `OrbArrow` | `up: Boolean` | 44 × 44 target (the handoff's accessibility section asks for 44, the artboard draws 44 × 40). |
| `HintRing` | `text: String`, `turning: Boolean` | Decision 7. |
| `DayCounter` | `count: Int` | `GlassSurface` circle; not placed by `WaterScreen` while `state.dayCount` is null. |
| `FeedbackLine` | `text: String` | Fixed height 20, single line. |

`WaterUiState(amountMl = 250, dayCount: Int? = null, showHint = true, sceneBlur = 18.dp, feedback = "")` is `@Immutable`. `OrbMode` and `CapPose` are enums with all designed values, so later changes add no types.

### 6. Layout from window size

A pure function, unit-tested without Compose:

```
waterLayout(window: DpSize, insets: WaterInsets): WaterLayout
```

`WaterLayout` holds the arrangement, the bottle's scale and top-left, the floor line, and the orb's and counter's positions. Rules, in dp:

- Top padding is `max(56, top inset + 12)`; bottom padding is `max(26, bottom inset + 8)`; side padding is `max(24, side inset + 8)`.
- The orb block is 156 + 10 + 20 high.
- **Tall or wide**: orb block centred horizontally, pinned to the bottom padding. Bottle scale `s = min(1, (orbTop − 16 − bottleTop) / 488)` where `bottleTop` keeps the drawn 112 from the window top (or the top padding + 56 when insets push it down) and 488 is cap top to glass base. The bottle is centred horizontally and scales from the centre of its base.
- **Short**: chosen when `s` would be below 0.6. The top padding becomes `max(16, top inset + 12)`, since the drawn 56 is the tall frame's status-bar allowance. The orb block takes a column of its own width plus the side padding at the end, centred vertically in the space under the counter's row. The bottle gets the remaining width at the start, centred there and scaled to fit both that width and the height between the paddings (never above 1). Halving the window was rejected: a 300-wide cover screen has halves narrower than the orb.
- **Wide** is the tall rule; the cap at `s ≤ 1` is what keeps the composition from growing. The canvas simply covers the window.
- The floor line sits 52 × `s` above the bottle's base, the drawn 548 against 600.
- The counter is at the top end inside the paddings in every arrangement.

0.6 and the inset margins are first guesses (D14) and are tuned on emulators in task group 5.

Alternative considered: window size classes (compact / medium / expanded). Rejected: the question here is whether the bottle fits above the orb, which is a height computation, and classes would put a 300 × 310 cover screen and a 360 × 740 phone in the same bucket.

### 7. Text on a circle

`HintRing` measures each character with `TextMeasurer`, computes the extra spacing that makes the total advance equal the circumference at radius 62, and draws each glyph rotated about the centre with its top pointing outward. The spacing computation is a pure function (`circularAdvances(widths, circumference)`), unit-tested. The turn is one `rememberInfiniteTransition` rotation applied with `graphicsLayer`, 30 s linear, not started when `Tokens.reduceMotion` is true. Turkish text is 48 characters against 45, so its spacing is tighter at the same size (D7).

### 8. Strings

Compose resources, `values/` and `values-tr/`. Android declares both locales; iOS lists `en` and `tr` in `CFBundleLocalizations`.

| Key | English | Turkish (proposed, to be confirmed) |
|---|---|---|
| `hint_ring` | TAP TO ADD · SWIPE TO ADJUST · HOLD TO POUR · | DOKUN EKLE · KAYDIR AYARLA · BASILI TUT DOLDUR · (decided, D7) |
| `unit_ml` | ml | ml |
| `orb_add` | Add %d ml | %d ml ekle |
| `orb_increase` | Increase by 50 ml | 50 ml artır |
| `orb_decrease` | Decrease by 50 ml | 50 ml azalt |
| `days_logged` | %d days logged | %d gün kaydedildi |

The scene, the bottle, the cap and the hint ring are hidden from accessibility services.

### 9. Platform shells

- Android: one `ComponentActivity`, edge to edge, no `screenOrientation`, resizable; the theme's window background is the screen background so nothing flashes before the first frame.
- iOS: SwiftUI `App` hosting the Compose view controller, ignoring safe areas (insets are handled in `waterLayout`); all orientations enabled; launch screen colour set to the background.
- **expect/actual**: none in this change. `systemReduceMotion()` and the inset APIs already come from bksd and Compose.

### 10. Tests and gates

- Unit (commonTest): `waterLayout` for 390 × 844, 412 × 915, 360 × 740, 844 × 390, 300 × 310, 840 × 900 and with large insets; `circularAdvances`; light and dark `MonoWaterColors` against the handoff's table.
- UI (`*UiTest`, iOS simulator): first launch shows no counter; tapping the orb changes nothing; arrow labels exist in both languages.
- Screenshots (`*ScreenshotTest`, bksd's `screenshot` convention): `WaterScreen` at 390 × 844 light and dark, short and wide windows, `DayCounter` with 7, 12 and 365, hint ring in Turkish. The ring is captured with `turning = false`.
- Gates for this repo: `:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck`, `detekt`. No ABI gate: nothing is published.
- By eye: emulator and simulator beside the canvas in both themes; a foldable and a flip emulator; the iOS 16 simulator runtime if installed.

### Candidates for bksd (D17)

Written without app types so they can move if a second app wants them; nothing moves in this change:

- Text on a circle (`HintRing`'s drawing and `circularAdvances`).
- The safe-padding helper `max(designed, inset + margin)`.

### Changed during apply

- **Blur scale**: the handoff's blur numbers are CSS values (a standard deviation). Compose's blur takes a radius, so the scene multiplies the value by 1.732 to look the same. The glass blur values (20 and 14) are passed to bksd unconverted and still need comparing with the canvas.
- **Layout enum**: `WaterArrangement` has `Tall` and `Short`; the wide window is the tall rule, as decision 6 says.
- **Stability config**: bksd's check looks for `build-logic/convention/compose-stability.conf` under the root project, so the repo carries a copy.
- **Turkish UI test**: the labels are tested in English only; Turkish is covered by the strings file and a screenshot of the Turkish hint ring.
- **Font**: Burak supplied the Outfit variable font; it replaced the copy downloaded from Google Fonts' repository (same version 1.100).

## Risks / Trade-offs

- [Composite build fails to substitute the KMP modules, or `build-logic` is included twice] → Task group 1 proves it first with an empty app. If it cannot be made to work, stop and ask Burak; the alternative offered in D1 was Maven local.
- [The shell cannot be applied before the bksd `GlassSurface` change] → Task group 4 starts with a check for it; groups 1 to 3 do not need it.
- [Compose Multiplatform 1.12.1 or Haze 1.7.2 may not support iOS 16] → Checked in group 1 by building at deployment target 16.0; if either needs a newer iOS, stop and ask (D10).
- [Outfit files must be downloaded] → Burak's OK is asked at that task, with source and size; until then previews use the platform default font.
- [Canvas gradients will not match CSS shadows exactly, especially the bottle's inset shadows] → Approximated with gradient strokes; compared against the canvas by eye, differences listed for Burak.
- [Short and wide arrangements are undesigned] → Thresholds marked as tunable; screenshots of both are shown to Burak before the change is archived.
- [Android 8 to 11 show a sharp scene and tint-only glass] → Accepted until the polish change (D9).
- [A blur of 18 over a full-screen canvas costs frames on weak phones] → The scene is static here; measured when blur starts animating in change 3.

## Open Questions

- Whether the launch-screen and window background should be the wall's top colour rather than `color.background`; decided by eye in group 5, no effect on specs or tasks.
