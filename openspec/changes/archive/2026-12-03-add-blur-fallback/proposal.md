# Proposal

## Why

On Android 8 to 11 the scene never blurs, so the bottle does not come into focus over the day, which is the app's main picture.

## What Changes

- On Android below 12 the room and the bottles are drawn sharp and soft and cross-faded.
- The scene takes the day's blur and a sharp flag in place of blur values already set to zero.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `water-screen`: a new requirement for systems without blur.

## Impact

- `water`: `Blurred`, `LowResolution`, `fadeLayer`, `RoomBackdrop` (moved out of `BottleScene`), `LocalNativeBlur` with a platform value. No dependency is added.
