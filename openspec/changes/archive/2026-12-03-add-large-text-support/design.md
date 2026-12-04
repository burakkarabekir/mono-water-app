# Design

No Public API section: the app publishes nothing.

## Context

Text sizes are in sp, so they follow the system's font scale; the circles are fixed in dp.

## Goals / Non-Goals

**Goals:** one helper that limits the font scale for a subtree, used by both circles.

**Non-Goals:** the deferred items in decisions.md.

## Decisions

- `CappedFontScale(max) { content }` provides a `LocalDensity` whose font scale is the system's, limited to `max`. `Orb` wraps its inner text with 1.3 and `DayCounter` with 1.15; both limits are named constants in `MonoWaterDimens`.
- `FeedbackLine`'s height is the larger of 20 and its text's line height at the current font scale, so it grows downward with the setting and the orb does not move. (A plain minimum height was tried first and let the 44-high Undo target stretch the line at the default size.)
- Tests: a UI test at font scale 2 asserts the orb's and counter's bounds are unchanged; screenshots at font scale 2 of 500 ml, a count of 365 and "Added 500 ml" with Undo.

### Changed during apply

- The feedback line is now up to 342 wide, centred on the orb and kept inside the window, because "Added 500 ml" with Undo did not fit the old 204 at double text size. The text gives way before Undo does.

## Risks / Trade-offs

- [At very large text the feedback line may reach the system navigation area] → It grows into the 26 bottom padding first; checked in the screenshot at scale 2.
