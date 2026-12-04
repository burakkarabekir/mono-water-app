# Decisions: add-reset-stop

Burak designed this on the canvas on 2026-12-03 ("Reset C · Swipe the orb down to Reset (chosen · Play)") and then asked Claude to carry on alone overnight. The behaviour below is read from his playable board; the four points under "Assumptions" are not in the board and were decided by Claude.

## Summary

When today has entries, the orb's amount can go one step below 50 ml to a Reset stop. Tapping the orb there removes today's entries, with Undo for 4 seconds.

## Decisions

### D1 - The design
- **Question**: How is a day reset?
- **Decision**: Option C on the canvas: swipe the orb down (or use the down arrow) to a Reset stop below 50 ml, then tap.
- **Alternatives**: The other reset options Burak explored on the canvas (not in the exported files).
- **Why**: Marked "chosen" on the canvas.
- **Depends on**: -

### Assumptions (Claude's, where the board is silent)

- After a reset the orb returns to the usual amount the person had before going to the stop. The board returns to 250 because it has no stored usual amount.
- The Reset stop is never saved as the usual amount.
- Going to the stop gives the same tick as any swipe step; the reset itself gives no haptic.
- Turkish: "Bugünü sıfırla", "Bugünü sıfırlamak için dokun", "Bırak, sonra sıfırlamak için dokun", "Bugün sıfırlandı".

### Read from the board (not asked)

- The stop exists only while today's total is above 0.
- At the stop the orb shows a 28 reset icon and "Reset today" (13 / 16, weight 600) with no number and no water; its label is "Reset today".
- The line reads "Tap to reset today" at rest and "Release, then tap to reset" while dragging at the stop.
- A tap at the stop resets; "Today reset" shows with Undo for 4 seconds; Undo restores the total.
- Holding at the stop still pours.

## Facts

- The logic is in `resetDay`, `undoReset`, `clamp` and `renderVals` of the playable board - source: `docs/monowater-design/reference-reset/project/Reset-C-Orb-Stop.dc.html`
- The still for dark - source: `docs/monowater-design/reference-reset/project/Reset-Dark.dc.html`
- Everything on screen derives from today's total and the logged-day count, so the scene, the counter and the reminders follow a reset without extra rules - source: `AGENTS.md`

## Out of scope

- Resetting other days, editing single entries, a confirmation dialog.

## Deferred

- Burak's check of the four assumptions - settle before: release
