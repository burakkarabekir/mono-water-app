# Decisions: add-bottle-fill

On 2026-12-03, while the orb waves were being built, Burak wrote "water level on bottle should be dynamic visually". There is no board for it; two questions were asked and the rest is recorded as assumptions.

## Summary

The bottle's water level follows today's total: empty at 0 ml, at today's drawn level at 2 litres. Its surface has the orb's two moving waves. Past 2 litres the first bottle stays full and the second fills.

## Decisions

### D1 - An empty day
- **Question**: The scale board puts 0 ml 40 above the bottle's floor. What does 0 ml look like?
- **Decision**: An empty bottle. The scale's 0 moves down to the floor and its ticks are spaced evenly up to the unchanged 2 L line, so the marker always sits at the water surface.
- **Alternatives**: A little water at 0 ml with the scale as on the board.
- **Why**: Burak's choice.
- **Depends on**: -

### D2 - Surface and motion
- **Question**: Waves and a smooth rise, or a flat surface?
- **Decision**: The orb's two waves on the bottle's surface; the level rises over 700 ms after an add and follows the count while pouring; still bubbles show only under water.
- **Alternatives**: Keep the flat elliptical surface and only move the level.
- **Why**: Burak's choice.
- **Depends on**: D1

### Assumptions (Claude's)

- While pouring, the level previews today's total plus the amount poured so far; a cancelled pour lets it sink back.
- The waves replace the elliptical surface. The ripple after a log in a sharp bottle becomes the same waves, briefly taller.
- The tick at 0 is not drawn, because it would fall outside the bottle's rounded corner; the marker still goes there.
- The bottle's water does not rock or slosh.
- With reduce motion on, the waves do not move and the level still changes.
- Above 4 litres both bottles are full.

## Facts

- Today's fixed water surface is 72 below the top of the bottle's body, which is exactly where the scale's 2 L line sits - source: `Bottle.kt`, `TotalScale.kt`
- The waves redraw the bottle every frame, and the bottle is usually blurred and feeds the glass behind the orb and counter - source: `BottleScene.kt`

## Out of scope

- A designed board for this; if one arrives it replaces these assumptions.

## Deferred

- Frame pacing on a real phone with the blurred, moving bottle - settle before: release
- Burak's check of the six assumptions - settle before: release
