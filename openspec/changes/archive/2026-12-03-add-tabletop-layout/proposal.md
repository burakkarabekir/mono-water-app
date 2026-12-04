# Proposal

## Why

Burak wants a half-folded phone on a table to show the bottle on the standing half and the control on the flat half.

## What Changes

- A new tabletop arrangement used while a hinge lies across the screen and the phone is half open.
- Android reads the hinge with Jetpack WindowManager.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `water-screen`: a new requirement for the tabletop arrangement.

## Impact

- `water`: `TabletopFold` with a platform `rememberTabletopFold`, a third `WaterArrangement`, a `fold` parameter on `waterLayout` and `WaterScreen`.
- Dependency: `androidx.window:window` in `androidMain` (approved by Burak).
