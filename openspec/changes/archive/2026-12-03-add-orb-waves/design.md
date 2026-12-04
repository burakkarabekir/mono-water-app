# Design

## Context

The orb's water is a gradient box with a 2 px edge whose height is animated in `Orb`.

## Goals / Non-Goals

- Goal: the board's motion, with tests that do not depend on the running waves.
- Non-goal: physics.

## Decisions

- **OrbWater.** One `Canvas`: a rotated group pivoting at the surface's middle draws the gradient body (extended 20 to each side and 24 below so a tilt shows no gap) and the two wave paths. Wave offsets come from an infinite transition; with reduce motion they stay at their start.
- **Angle.** One `Animatable`: a repeating rock while dragging or pouring, a single slosh when `sloshToken` changes, 0 with reduce motion.
- **Slosh source.** `reduceOrb` emits `OrbEffect.Slosh` on release of a drag or pour and on arrows; `produceWaterState` counts them into `WaterUiState.sloshToken`.

## Risks / Trade-offs

- The waves redraw a 116-wide canvas continuously while the screen is open. Accepted as the design; nothing else on the screen is invalidated.
