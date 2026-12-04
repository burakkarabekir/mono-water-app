# Design

## Context

`waterLayout(window, insets)` chooses between the tall and short arrangements from the window's size alone.

## Goals / Non-Goals

- Goal: one more arrangement chosen from the hinge's position.
- Non-goal: any change when no hinge is reported.

## Decisions

- `TabletopFold(hingeTop, hingeBottom)` is the hinge's band in window coordinates, or null. Android's `rememberTabletopFold` collects `WindowInfoTracker.windowLayoutInfo` and keeps only a half-opened folding feature with horizontal orientation. iOS returns null.
- `WaterStoreHost` reads it and passes it to the stateless `WaterScreen`, which passes it to `waterLayout`. Tests and screenshots pass a fold directly.
- `waterLayout` tries the tabletop arrangement first and falls back to the existing code when it does not fit, so every existing layout result is unchanged.

## Risks / Trade-offs

- The emulator cannot produce the half-opened state by itself, so the check used the system's test setting. A real device is unverified.
