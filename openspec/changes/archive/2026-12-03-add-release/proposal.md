# Proposal

## Why

The app is feature-complete for v1 and has no icon, no signing, no CI and none of the texts the stores require.

## What Changes

- An app icon on Android and iOS, drawn from the bottle.
- Release signing on Android from an untracked `keystore.properties`.
- One version (`version` in `gradle.properties`) with a derived Android version code; the application ID moves to `appId` in `gradle.properties`.
- GitHub Actions: checks on `develop` and pull requests; a signed AAB for each `v*` tag on `main`.
- An Xcode Cloud post-clone script.
- Store listing, privacy policy, privacy-label answers and a release checklist under `docs/release/`.

## Capabilities

### New Capabilities

- `release`: versioning, signing, the tag-driven pipeline and the privacy statements.

### Modified Capabilities

- `app-shell`: the app identity requirement gains the icon.

## Impact

- `settings.gradle.kts`, `gradle.properties`, `androidApp/build.gradle.kts`, the Android manifest and resources, the iOS asset catalog and `Config.xcconfig`, `.github/workflows/`, `iosApp/ci_scripts/`, `bksd.ref`, `docs/release/`, `docs/app-icon/`.
- No dependency is added. No behaviour inside the app changes.
