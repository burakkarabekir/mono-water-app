# Design

## Context

Measured on the Pixel emulator (API 37), light and dark, before this change. Ratios are worst case / median.

| Text | Light | Dark |
|---|---|---|
| Hint ring | 11.8 / 12.0 | 17.0 / 17.2 |
| Orb amount at 250 | 6.1 / 13.6 | 5.2 / 14.1 |
| Orb amount over full water | 5.8 / 7.5 | 4.6 / 5.5 |
| Orb "ml" over full water | 6.4 / 6.6 | 5.6 / 5.7 |
| Day counter | 14.6 | 10.3 |
| Feedback text | 4.6 / 5.7 (4.1 in the glow) | 8.7 / 8.9 |
| Undo | 3.55 / 4.4 (3.1 in the glow) | 9.6 / 9.7 |
| Scale marker text | 12.3 / 12.4 | 17.2 / 17.2 |
| Scale labels | 3.96 / 6.2 | 7.6 / 7.9 |

After this change, light theme, same method: feedback text 6.0 / 7.5, Undo 7.2 / 8.8, scale labels 4.9 / 5.3 ("1 L") and 6.1 / 9.4 ("2 L"), "Tap to reset today" at least 5.5. During the first-glass glow, which lasts 1.8 seconds, Undo is 5.3 / 7.2 and the feedback text 4.4 / 6.0.

## Goals / Non-Goals

- Goal: every text at 4.5:1 or better in its worst measured place, outside the first-glass glow.
- Non-goal: changing any dark-theme colour or any shape colour.

## Decisions

- **Colours.** `textSecondary` light becomes `#23434F`. `MonoWaterColors.accentText` is new: `#083F56` in light, equal to the accent in dark. Only Undo uses it.
- **Plural.** `days_logged` and `days_logged_reminder` become plural resources.
- **Keyboard.** `Modifier.focusRing(shape)` draws the ring while focused; `Modifier.keyActivation(onActivate)` makes a non-clickable control focusable and acts on Enter and Space. The orb and the bottle use both; the arrows, counter and Undo already use `clickable` and only gain the ring.
- **Orb actions.** `customActions` on the orb's semantics dispatch `Increase` and `Decrease`.

## Risks / Trade-offs

- The measurement samples a few states; a colour could still dip in an unsampled one. Accepted.
