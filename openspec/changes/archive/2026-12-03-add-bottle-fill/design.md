# Design

## Context

`Bottle` draws a fixed water rectangle and an elliptical surface. `drawWavyWater` exists for the orb.

## Goals / Non-Goals

- Goal: one wave drawing shared by the orb and the bottle.
- Non-goal: rocking or sloshing in the bottle.

## Decisions

- **Rule.** `fillFor(totalMl)` returns the first and second bottle's fraction. The state exposes `fillMl` = today's total + what is being saved + what has been poured so far.
- **Drawing.** `drawWavyWater` takes explicit bounds and an amplitude. `Bottle` animates its own level (700 ms ease-out, 120 ms linear while pouring) and draws the water from that level down, clipped to the body.
- **Scale.** `TotalScale` uses zero at 488 and a span of 324 in bottle units, and skips the tick at 0.

## Risks / Trade-offs

- Moving waves under a blur redraw the blurred layer and the glass behind the controls every frame. On the Pixel emulator, idle with a blurred bottle for 6 seconds: 304 frames, median 17 ms, 99th percentile 20 ms. A real phone is deferred.
