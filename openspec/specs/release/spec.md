# release Specification

## Purpose

How the water app is versioned, signed, checked in CI and built for the stores from a version tag, and what it states about privacy.

## Requirements

### Requirement: One version
The app's version SHALL be read from one property and the Android version code SHALL be derived from it as major × 10000 + minor × 100 + patch.

#### Scenario: First build
- **WHEN** the version is 0.1.0
- **THEN** the Android build carries version name 0.1.0 and version code 100

#### Scenario: Later build
- **WHEN** the version is 1.2.3
- **THEN** the version code is 10203

### Requirement: Release signing
A release bundle SHALL be signed with the key named in an untracked `keystore.properties`, and no key, password or keystore SHALL be stored in the repository.

#### Scenario: Keystore present
- **WHEN** `keystore.properties` names a keystore
- **THEN** `bundleRelease` produces a bundle signed with it

#### Scenario: Keystore absent
- **WHEN** there is no `keystore.properties`
- **THEN** `bundleRelease` still builds, unsigned

### Requirement: Checks on every change
Every push to `develop` and every pull request SHALL run the Android build, the host tests, the stability check and the lint gates in CI against the bksd commit named in `bksd.ref`.

#### Scenario: Push to develop
- **WHEN** a commit is pushed to `develop`
- **THEN** the Android checks run against the pinned bksd commit

### Requirement: Tag-driven release
A tag beginning with `v` SHALL produce a signed Android bundle only when the tag is on `main`, equals `v` followed by the version, and the iOS configuration carries the same version.

#### Scenario: Matching tag on main
- **WHEN** `v0.1.0` is pushed on `main` and the version is 0.1.0
- **THEN** a signed bundle is built and kept, and sent to the Play internal track as a draft when a Play account is configured

#### Scenario: Tag off main
- **WHEN** a `v` tag points at a commit that is not on `main`
- **THEN** the workflow fails before building

#### Scenario: Mismatched version
- **WHEN** the tag is `v0.2.0` and the version is 0.1.0
- **THEN** the workflow fails before building

### Requirement: Nothing leaves the phone
The app SHALL make no network request and SHALL include no component that sends data off the device, and the privacy policy and the stores' privacy answers SHALL say that no data is collected.

#### Scenario: Store forms
- **WHEN** the privacy forms are filled in
- **THEN** both stores show that no data is collected

#### Scenario: A collector is added
- **WHEN** a later change adds a crash reporter, analytics or a network call
- **THEN** the policy and the privacy answers change in the same change
