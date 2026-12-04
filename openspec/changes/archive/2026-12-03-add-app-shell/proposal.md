# Proposal

## Why

The water app is the first store release on bksd (`docs/monowater-v1-brief.md`, "Why this app") and nothing of it exists yet. This change is step 1 of the brief's suggested order: a project that builds on both platforms against the SDKs, and the one screen drawn exactly as designed, so every later change adds behaviour to something that already looks right. It settles the brief's open questions 1, 4, 10 and 12.

## What Changes

- A new Gradle project in this repo that builds the app for Android (minSdk 26) and iOS (16) and uses bksd from a sibling checkout through a composite build, with bksd's convention plugins and version catalog.
- Application and bundle ID `com.bksd.mono.water`, display name "Water" (both provisional, decisions D4 and D5).
- Light and graphite dark themes following the system setting, with the Outfit font bundled.
- English and Turkish strings.
- The single screen in its first-launch state: bottle scene blurred at 18, the orb showing 250 ml with its arrows, the hint ring turning, an empty feedback line. No gesture does anything.
- The day counter as a component, shown in previews and screenshot tests only.
- Three window-size arrangements (tall, short, wide) with orientation unlocked, so phones, flip phones and unfolded foldables lay out sensibly.
- `AGENTS.md` for this repo: how it relates to bksd, the gates, the workflow.
- Depends on a bksd change, planned separately and applied first: `GlassSurface` accepting a per-call blur radius and tint (decisions D12, D13).

## Capabilities

### New Capabilities

- `app-shell`: what the installed app is: platforms and minimum versions, identity, languages, theme following the system, and what a cold start shows.
- `water-screen`: the single screen's appearance and layout: scene, orb, hint ring, day counter, feedback line and the window-size arrangements.

### Modified Capabilities

None.

## Impact

- New: `settings.gradle.kts`, root build, `composeApp/` (shared code), `androidApp/`, `iosApp/` (Xcode project), `AGENTS.md`.
- Dependencies, all from bksd's catalog: `:design-tokens` and `:components` of bksd; Compose Multiplatform resources; Roborazzi for screenshot tests through bksd's `screenshot` convention. New asset: the Outfit font files (Open Font License), which have to be downloaded.
- bksd: no change from this repo. The shell cannot be applied until the `GlassSurface` change exists in the sibling checkout.
- Requires `../bksd` to be present to build.
