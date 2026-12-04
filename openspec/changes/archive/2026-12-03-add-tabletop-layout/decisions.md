# Decisions: add-tabletop-layout

The polish step's second leftover. Burak decided on 2026-12-02 (`add-app-shell` D15) that a half-folded phone puts the bottle on the upper half and the orb on the lower half, using Jetpack WindowManager, and on 2026-12-03 approved adding that library to bksd's catalog ("Add it, build half-folded").

## Summary

When a folding phone is half open with its hinge lying across the screen, the bottle stands on the upper half and the orb sits on the lower half.

## Decisions

### D1 - Which postures
- **Question**: D15 names upper and lower halves. What about a half-open phone whose hinge runs top to bottom (a book)?
- **Decision**: Only a hinge lying across the screen changes the layout. A book posture keeps the normal layout. Claude's choice.
- **Alternatives**: Bottle left of the hinge and orb right of it.
- **Why**: D15 does not cover it and no board exists; Burak's rule is to not invent behaviour.
- **Depends on**: -

### Assumptions (Claude's, no board exists)

- The bottle is centred, scaled to fit the upper half, and its foot ends 16 above the hinge.
- The orb with its feedback line is centred in the lower half, at least 16 below the hinge.
- The day counter stays at the top end corner. The room, floor and scale follow the bottle as in the other arrangements.
- If the bottle would be smaller than 0.3 of its drawn size, or the orb would not fit below the hinge, the fold is ignored.
- A flat or closed phone, and iOS, are unchanged.

## Facts

- The emulator image reports the hinge but always as flat; half-opened was set through the system's `display_features` test setting - source: `MonoWater_Fold` emulator, 2026-12-03
- `androidx.window` 1.5.1 is in bksd's catalog - source: bksd commit 989b8e2

## Out of scope

- The book posture.
- A real folding phone; none was available.

## Deferred

- A board for the half-folded screen, and a check on a real folding phone - settle before: release
