# Proposal

## Why

Burak wants the bottle's water level to show the day's progress visually.

## What Changes

- **BREAKING (look)**: the bottle is empty at 0 ml and fills to today's level at 2 litres; the second bottle fills from 2 to 4 litres.
- The bottle's water surface has two moving waves in place of the ellipse.
- The total scale's ticks are respaced so its marker is at the water surface.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `day-progress`: a new requirement for the bottle's level; the bubbles requirement's ripple wording.
- `total-scale`: the marker sits at the water surface.

## Impact

- `domain`: `fillFor(totalMl)`. `water`: `Bottle` draws a level and waves; `BottleScene`, `WaterScreen` and the state pass the fill; `TotalScale` constants. Nearly every screenshot changes.
