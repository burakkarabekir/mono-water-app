# Decisions: add-release

Interview with Burak on 2026-12-03, in two rounds. This is change 7 of the brief.

## Summary

The app gets an icon, release signing, a version scheme, CI, a tag-driven Android release workflow, an Xcode Cloud script, and the texts both stores ask for. Nothing is uploaded and no account is touched; the name and ID are still open.

## Decisions

### D1 - Store name and application ID
- **Question**: The name and ID were left open in `add-app-shell` (D4, D5). What are they?
- **Decision**: Decide later. Everything else is built; the working name "Water" and `com.bksd.mono.water` stay, in one place each.
- **Alternatives**: Keep Water / com.bksd.mono.water; a new name now.
- **Why**: Burak's choice.
- **Depends on**: -

### D2 - Crash reporting
- **Question**: Brief question 11: is a crash reporter acceptable with "nothing leaves the phone"?
- **Decision**: No crash reporter for now. Burak first chose Sentry as in Lumen and approved creating the projects, then answered "no need to add sentry for now"; the later answer stands and no Sentry project was created.
- **Alternatives**: Sentry on both platforms.
- **Why**: Burak's choice. The privacy labels stay "no data collected".
- **Depends on**: -

### D3 - App icon
- **Question**: Where does the icon come from?
- **Decision**: Drawn from the app's bottle as a first version that can be replaced.
- **Alternatives**: A design on the canvas; the orb.
- **Why**: Burak's choice.
- **Depends on**: -

### D4 - Pipeline
- **Question**: How are release builds produced?
- **Decision**: As in Lumen: a `v*` tag on `main` builds a signed AAB in GitHub Actions and starts an Xcode Cloud workflow.
- **Alternatives**: Checks only and release by hand; GitHub Actions with fastlane for both.
- **Why**: Burak's choice.
- **Depends on**: -

### D5 - First version
- **Question**: Which version does the first store build carry?
- **Decision**: 0.1.0, to the internal track and TestFlight first. 1.0.0 is the public launch.
- **Alternatives**: 1.0.0 straight away.
- **Why**: Burak's choice.
- **Depends on**: D4

### Assumptions (Claude's)

- Privacy policy: written in English and Turkish as a file in the repo; where it is hosted is decided with the name. Burak's answer to that question was about Sentry and did not name a host.
- The Android version code is derived from the version: major × 10000 + minor × 100 + patch.
- bksd is fetched in CI at the commit named in `bksd.ref`, because the app builds against a sibling checkout.
- The iOS job in CI runs on pull requests and by hand, not on every push: macOS minutes on a private repository count ten times.
- Code shrinking stays off, as bksd's convention sets it.
- The Play upload is a draft on the internal track.
- The icon has no themed (monochrome) layer.
- Android backup stays on (`allowBackup`), and the policy says so.

## Facts

- An unsigned and a signed release bundle build locally (signed with a throwaway key that was deleted) - source: `bundleRelease`, `jarsigner -verify`, 2026-12-03
- The Play API cannot create an app; the first AAB is uploaded by hand - source: Lumen's release work
- Xcode Cloud needs Java installed in `ci_post_clone.sh` and a registered device - source: Lumen's release work

## Out of scope

- Creating a keystore, any secret, any store entry or any account; uploading anything.
- Screenshots and the Play feature graphic.
- A crash reporter.

## Deferred

- Store name, application ID and where the policy is hosted - settle before: first upload
- Crash reporting, if the stores' own numbers are not enough - settle before: public 1.0.0
- Code shrinking (R8) - settle before: public 1.0.0
- A designed icon and a monochrome layer - settle before: public 1.0.0
