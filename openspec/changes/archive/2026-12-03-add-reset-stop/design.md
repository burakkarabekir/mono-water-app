# Design

No Public API section: the app publishes nothing.

## Context

MVI as in `AGENTS.md`: gesture rules live in `reduceOrb`; `produceWaterState` performs effects.

## Goals / Non-Goals

**Goals:** the Reset stop is one more value of the amount (0), so swiping, arrows and persistence keep one code path.

**Non-Goals:** any new intent or screen.

## Decisions

- `RESET_STOP_ML = 0`. `reduceOrb` gains `canReset: Boolean`; the lower clamp for drags and the down arrow is 0 when it is true, else 50. A tap or accessibility activation at 0 yields `OrbEffect.ResetDay` instead of a log.
- `EntryStore.removeDay(day): Outcome<List<SavedEntry>, EntryStoreFault>` returns what it removed; `restore(entries)` re-inserts them. `SavedEntry(amountMl, loggedAtMillis, day, source)` is a domain type.
- The producer keeps the last amount above 0. It persists the amount only when above 0. After a reset, and whenever the total falls to 0 while the amount is 0, the amount returns to the kept one. Reset and its Undo re-plan reminders.
- `WaterFeedback` gains `TapToReset`, `ReleaseThenReset` and `DayReset` (with Undo). `WaterUiState.atReset` tells the orb to show `ResetIcon` and the label in place of the amount.
- Tests: reducer (clamp with and without entries, tap at the stop, arrows), state (reset removes today only, Undo restores, amount returns, not persisted, feedback texts), `*DeviceTest` for `removeDay` and `restore`, screenshots of the stop in light and dark against `Reset-Dark.dc.html`.

### Changed during apply

- **Bug found on the emulator and fixed:** swiping down step by step overwrote the kept usual amount, so a reset returned to 50 ml. The kept amount is now updated only while no touch is in progress; a state test swipes step by step.
- **Emulator check:** log, swipe down to "Reset today", tap ("Today reset" with Undo, counter gone, orb back at 250 ml), Undo within 4 seconds (counter back).
- While "Added N ml" is still showing, it takes precedence over "Tap to reset today", as in the board.

## Risks / Trade-offs

- [A reset is one tap after a deliberate swipe, with no confirmation] → As designed; Undo covers 4 seconds.
- [Undo re-inserts rows with new ids] → Nothing refers to entry ids across sessions.
