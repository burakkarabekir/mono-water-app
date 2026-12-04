# Decisions: add-app-shell

Confirmed with Burak on 2026-12-02.

## Summary

The water app gets its own repository beside bksd and uses the SDKs through a Gradle composite build. This change creates the project, the light and graphite themes with the Outfit font, and the single screen in its first-launch state with no behaviour: bottle scene, orb, turning hint ring and a day counter that is built but not shown. The screen lays out from the window size in three arrangements so phones, flip phones and unfolded foldables are covered. English and Turkish ship from the start.

## Decisions

### D1 - Where the app lives
- **Question**: Where should the water app live, given bksd is not published anywhere remote?
- **Decision**: Its own repository, consuming a sibling bksd checkout through a composite build (`includeBuild`).
- **Alternatives**: New modules inside the bksd repo (recommended); own repo consuming bksd from Maven local.
- **Why**: Not stated.
- **Depends on**: -

### D2 - Repository path
- **Question**: Where is the new repository created?
- **Decision**: `/Users/bksd/development/StudioProjects/mono-water-app`, with bksd found at `../bksd` (overridable by a Gradle property). Local git only; a remote is Burak's call.
- **Alternatives**: `StudioProjects/mono-water`.
- **Why**: Matches the other app folders (`lumen-app`, `hodri-app`).
- **Depends on**: D1

### D3 - Where the app is planned
- **Question**: Where do the app's OpenSpec changes and specs live?
- **Decision**: In the app repo: its own `openspec/` root with the careful-planning schema and skills copied from bksd, and its own `AGENTS.md`.
- **Alternatives**: bksd's `openspec/`.
- **Why**: Keeps app plans out of the public SDK repo.
- **Depends on**: D1

### D4 - App name
- **Question**: What is the app called?
- **Decision**: Decide later. Working name for modules and packages; display name "Water". The store name is settled before the release change.
- **Alternatives**: "Clear", "Pour".
- **Why**: -
- **Depends on**: -

### D5 - Application and bundle ID
- **Question**: Which namespace do the application ID and the iOS bundle ID use?
- **Decision**: `com.bksd.<app>`: `com.bksd.mono.water` while the name is open. It must be final before the first store upload.
- **Alternatives**: A namespace other than `com.bksd`.
- **Why**: -
- **Depends on**: D4

### D6 - Languages at launch
- **Question**: Which languages does the app ship with?
- **Decision**: English and Turkish.
- **Alternatives**: English only (recommended).
- **Why**: Not stated.
- **Depends on**: -

### D7 - Turkish hint ring text
- **Question**: What does the Turkish hint ring say?
- **Decision**: `DOKUN EKLE · KAYDIR AYARLA · BASILI TUT DOLDUR ·` (48 characters; English is 45). Same type size, slightly tighter spacing.
- **Alternatives**: `… BASILI TUT DÖK ·` (45 characters, recommended); Burak's own wording.
- **Why**: Not stated.
- **Depends on**: D6

### D8 - Dark theme
- **Question**: Which dark theme does the app use?
- **Decision**: Graphite. The app follows the system light/dark setting; there is no in-app switch.
- **Alternatives**: Navy (one board only).
- **Why**: Graphite is drawn for every state.
- **Depends on**: -

### D9 - Minimum Android version
- **Question**: What is the minimum Android version?
- **Decision**: Android 8 (API 26). Android 8 to 11 show the scene sharp until the blur fallback is built in the accessibility-and-polish change.
- **Alternatives**: Android 12 (API 31).
- **Why**: bksd's default; keeps older phones.
- **Depends on**: -

### D10 - Minimum iOS version
- **Question**: What is the minimum iOS version?
- **Decision**: iOS 16.
- **Alternatives**: iOS 17 (recommended); iOS 18.2 (as the bksd sample).
- **Why**: Not stated.
- **Depends on**: -

### D11 - Where the design's values live
- **Question**: Do the handoff's tokens enter bksd `design-tokens` or stay in the app?
- **Decision**: The app supplies a bksd `Theme` for what maps to bksd's roles (background, text, secondary text, accent, on-accent, Outfit type, glass) and keeps orb, scene, bottle, cap and counter values in the app. No change to `design-tokens`.
- **Alternatives**: Extend the `design-tokens` contract.
- **Why**: The values are specific to this app.
- **Depends on**: -

### D12 - Frosted glass
- **Question**: How do the orb (blur 20) and the day counter (blur 14) get their glass, when bksd's `GlassSurface` takes one blur radius and one tint from the theme?
- **Decision**: Extend bksd's `GlassSurface` so a call can set its own blur radius and tint. The app uses `GlassSurface`, not Haze directly.
- **Alternatives**: Haze directly in the app (recommended); `GlassSurface` as it is, with one surface off-design.
- **Why**: Not stated; consistent with D17.
- **Depends on**: -

### D13 - Order of the two changes
- **Question**: In which order are the app shell and the bksd `GlassSurface` change planned?
- **Decision**: The app shell is planned now and records what it needs. The bksd change is proposed next, in bksd's OpenSpec, and is applied before the shell.
- **Alternatives**: Plan the bksd change first.
- **Why**: -
- **Depends on**: D12

### D14 - Screen sizes, foldables and flip phones
- **Question**: How does the screen adapt beyond the drawn 390 × 844 frame? Burak: foldables and flip phones (small screens) are supported.
- **Decision**: Layout follows the window's size, never the device type, and orientation is not locked. Three arrangements: **tall** (the designed stack; the bottle is centred and shrinks uniformly to keep 16 above the orb), **short** (flip cover, landscape, split screen: bottle on the left, orb and feedback line on the right), **wide** (unfolded: the designed composition centred, the bottle never larger than drawn, the room filling the window). Orb, counter and paddings keep their size. Thresholds are first guesses to tune on emulators.
- **Alternatives**: One stack scaled to fit; draw the boards first and build only 390 × 844 for now.
- **Why**: Burak wants foldables and flip phones supported.
- **Depends on**: -

### D15 - Half-folded posture
- **Question**: Does the app react to a half-folded phone by putting the bottle on the upper half and the orb on the lower half?
- **Decision**: Yes, in the accessibility-and-polish change, not in the shell. It adds Jetpack WindowManager on Android.
- **Alternatives**: Not in v1 (recommended).
- **Why**: Not stated.
- **Depends on**: D14

### D16 - What the shell shows
- **Question**: Which state does the shell show, having no logging and no data?
- **Decision**: First launch: no day counter, hint ring visible and turning, 250 ml, scene at blur 18. The day counter is built and appears in previews and screenshot tests only.
- **Alternatives**: Empty day with a placeholder count of 12.
- **Why**: It is what a real first start looks like; no made-up data on device.
- **Depends on**: -

### D17 - SDK and app boundary
- **Question**: (Stated by Burak during the interview.)
- **Decision**: Code may be added to bksd when it would be shared across apps. SDKs never depend on an application.
- **Alternatives**: -
- **Why**: Burak: "you can add codes to sdk if it'd be a shared code across apps, sdk's should not depend on the applications."
- **Depends on**: -

### Confirmed from the brief (not asked again)

The "Decided with Burak (2026-12-02)" list in `docs/monowater-v1-brief.md` stands: one screen; free, no account, no backend; no daily goal; gesture control; blurred bottle; second bottle and bubbles past 2 litres; cap; day counter; gentle reminders asked on the counter; no AI model; Android and iOS on Compose Multiplatform and bksd with the same design.

## Facts

- bksd's convention plugins read `projectApplicationId`, `projectMinSdkVersion`, `projectTargetSdkVersion`, `projectCompileSdkVersion`, `projectVersionCode` and `projectVersionName` from the applying build's `libs` catalog - source: `../bksd/build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt`
- bksd: Kotlin 2.4.20, AGP 9.5.3, Compose Multiplatform 1.12.1, compile and target SDK 37, minSdk 26, Haze 1.7.2, Roborazzi 1.80.0 - source: `../bksd/gradle/libs.versions.toml`
- bksd artifact IDs are `bksd-<path>` (for example `bksd-components` for `:components`), so a composite build needs explicit dependency substitutions - source: `../bksd/AGENTS.md`, Naming
- `GlassSurface(modifier, shape, backdrop, rim, content)` takes its tint and blur radius from `Tokens.glass` only and renders the tint alone without a backdrop or on Android below 12 - source: `../bksd/components/src/commonMain/kotlin/com/bksd/components/GlassSurface.kt`
- `checkComposeStability` is registered by the `cmp.library` convention, which `cmp.application` applies, so the app gets it - source: `../bksd/build-logic/convention/src/main/kotlin/CmpLibraryConventionPlugin.kt`
- The bksd sample's iOS deployment target is 18.2 and its bundle ID `com.bksd.sample` - source: `../bksd/sample/iosApp/`
- First launch differs from the empty day only by the missing day counter; both show the hint ring and blur 18 - source: diff of `First-Launch.dc.html` and `Empty-Day.dc.html`
- The hint ring is 11 px, weight 600, on a circle of radius 62, spaced to a text length of 387 - source: `Empty-Day.dc.html` line 90
- The design's glass also raises saturation to 1.3 (`backdrop-filter: blur(20px) saturate(1.3)`) - source: `Empty-Day.dc.html` lines 64 and 75
- Compose's `Modifier.blur` needs Android 12; not re-verified today - source: `docs/monowater-design-handoff.md` section 11

## Out of scope

- Any behaviour: gestures, logging, storage, Undo, the feedback line's content, blur changes, cap motion, bubbles, the second bottle, haptics, reminders.
- The day counter on device (D16), its glow and the reminder loop.
- Blur fallback for Android 8 to 11, half-folded layout, screen-reader work beyond labels, large text, reduced-motion alternatives other than stopping the hint ring (accessibility-and-polish change).
- App icon, splash colour, signing, store listings, CI.
- Any change to bksd from this repo. The `GlassSurface` extension is its own bksd change (D13).
- Tablets as a designed target: they get the wide arrangement and nothing more.

## Deferred

- Turkish wording of the accessibility labels (proposals are in design.md) - settle before: implementation
- Whether the glass's missing saturation (left out in bksd `glass-surface-overrides`, D3) is visible on device - settle before: this change is archived
- Fallback if the composite build cannot substitute the KMP modules (the alternative in D1 was Maven local) - settle before: implementation, only if task group 1 fails
- Commit policy for this repo (bksd: commit freely after gates, never push) - settle before: implementation
- Brief open question 2 (blur reference), 13 (bottles past 4 litres) - settle before: change 3, day and blur
- Brief open question 3 (units), 7 (how long Undo stays) - settle before: change 2, logging
- Brief open question 5 (notification card), 8 (prompt duration), 9 (back-off numbers) - settle before: change 5, reminders
- Brief open question 6 (day boundary) - settle before: change 2, logging (entries are stored with their day)
- Brief open question 11 (crash reporting) - settle before: change 7, release
- Final app name and application ID (D4, D5) - settle before: change 7, release
