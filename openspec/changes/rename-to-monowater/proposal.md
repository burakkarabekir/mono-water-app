# Proposal

## Why

The app's store name and ID were left open until release. Burak chose MonoWater on 2026-12-04, and the ID cannot change after the first upload.

## What Changes

- The name under the icon is MonoWater on Android and iOS.
- The application ID is `com.bksd.mono.water` on both platforms; the iOS bundle ID no longer has the team ID appended.
- Store listing, privacy policy and release checklist use the new name.

## Capabilities

### Modified Capabilities

- `app-shell`: the App identity requirement names MonoWater and `com.bksd.mono.water`.

## Impact

A build installed under the old ID is a different app to the device; its data does not carry over. Nothing was uploaded under the old ID.
