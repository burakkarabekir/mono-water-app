# Design

## Context

`produceWaterState` already owns one `sceneSharp` flag (pour and cap). `BottleScene` animates each bottle's placement and is hidden from screen readers as a whole.

## Goals / Non-Goals

- Goal: the scale follows the bottle through every arrangement and through the two-bottle move.
- Non-goal: any change to storage, reminders or haptics.

## Decisions

- **Rule in domain.** `scaleFor(totalMl)` returns which bottle carries the scale, the marker's fraction of the scale and the two litre labels. Pure and unit-tested.
- **State.** `WaterUiState` gains `totalMl` and `scaleVisible`. `scaleVisible = held || peeking`; `sceneSharp` also includes it. A peek is a counter bumped on each successful add; one `LaunchedEffect` keyed on it holds the scale for 2 seconds, so a second add restarts the time.
- **Intents.** `BottlePressed`, `BottleReleased`, `BottleActivated` go through `reduceOrb` as effects (`HoldScale`, `PeekScale`) and never change the orb gesture.
- **Drawing.** `TotalScale` is one `Canvas` with a text measurer, drawn inside `BottleScene` on top of the bottles at the carrying bottle's animated placement, unblurred. Lines scale with the bottle; text does not.
- **Touch.** `BottleButton` sits in `WaterScreen` under the counter and orb, covering the visible bottles' bounding box. It reports press and release from one `pointerInput` and exposes a button with the label and a click action.
- **Marker text fit.** `WaterLayout` gains `scaleEndLimit`: the window's right edge minus the margin in the tall arrangement, the orb's left edge minus the margin in the short one.

## Risks / Trade-offs

- The marker text over the bottle's inner ticks can look busy on very small bottles. Accepted; checked in screenshots.
- On Android 8 to 11 the scene is already sharp, so only the scale appears. The blur fallback is a separate change.
