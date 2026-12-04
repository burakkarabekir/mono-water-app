# Decisions: add-day-and-blur

Confirmed with Burak on 2026-12-03.

## Summary

The screen starts reflecting the day. The scene's blur follows today's total and is sharp at 2 litres; the day counter appears after the first entry ever and counts days with at least one entry; the first glass of a day makes the orb and the counter glow. Past 2 litres a second bottle comes in and clears over the next 2 litres, and logs send bubbles through every sharp bottle. Undo reverses all of it.

## Decisions

### D1 - Blur reference
- **Question**: What does the blur measure against (brief open question 2)?
- **Decision**: A fixed 2 litres, never shown to the person.
- **Alternatives**: The person's usual daily amount after a week of data.
- **Why**: As designed; the second bottle and bubbles are built around 2 and 4 litres.
- **Depends on**: -

### D2 - Past 4 litres
- **Question**: What happens past 4 litres in a day (brief open question 13)?
- **Decision**: Two bottles at most. Past 4 litres both are sharp and each log sends bubbles through both.
- **Alternatives**: A third bottle.
- **Why**: The app should not reward very high intake.
- **Depends on**: -

### D3 - First-glass glow timing
- **Question**: How long is the first-glass glow (not designed)?
- **Decision**: 200 ms in, 1 s hold, 600 ms out, tuned on device afterwards.
- **Alternatives**: 150 in, 500 hold, 400 out.
- **Why**: The handoff's suggestion.
- **Depends on**: -

### D4 - Undo across 2 litres
- **Question**: What happens when Undo takes the total back to 2 litres or less after the second bottle appeared (not designed)?
- **Decision**: The second bottle leaves the way it came and the first returns to the centre. The scene always matches the total.
- **Alternatives**: The second bottle stays for the rest of the day.
- **Why**: -
- **Depends on**: -

### D5 - Two bottles in short windows
- **Question**: How are two bottles shown in short windows (not designed)?
- **Decision**: The same rule, scaled: both at 0.72 of the single bottle's size, shifted apart by the same proportion, inside the bottle's area.
- **Alternatives**: Short windows never show a second bottle.
- **Why**: Consistent behaviour in every window.
- **Depends on**: -

### D6 - Two bottles in dark
- **Question**: The two-bottle state is drawn only in light; what does dark use?
- **Decision**: The graphite bottle at the same positions and timings.
- **Alternatives**: One bottle in dark until a board is drawn.
- **Why**: The handoff's suggestion.
- **Depends on**: -

### D7 - Reduced motion
- **Question**: How does the new motion behave with the system's reduce-motion setting on?
- **Decision**: Calm versions now: no bubbles or ripple; bottles change places with a cross-fade; blur changes and the glow fade without movement.
- **Alternatives**: Leave it all to the polish change.
- **Why**: -
- **Depends on**: -

### D8 - Counts of 1,000 and more
- **Question**: What does the 44 circle do with four digits?
- **Decision**: Decide when it matters. Nothing is built for it now.
- **Alternatives**: Shrink the number (recommended).
- **Why**: Nobody reaches 1,000 logged days for almost three years.
- **Depends on**: -

### Confirmed from the brief, the handoff and the prototype (not asked again)

- Blur level is 18 × max(0, 1 − today's total ÷ 2000), changing over 400 ms.
- Past 2,000 ml the room and bottle 1 are sharp; bottle 1 moves 84 left at 0.72 scale; bottle 2 comes in from 260 right of centre to 84 right at 0.72 scale, fading in over 400 ms, with blur 18 × max(0, 1 − (total − 2000) ÷ 2000). Both moves take 700 ms on a spring. Bottles scale from the centre of their base and each has its own floor shadow.
- On each log, every bottle that is sharp after it (bottle 1 from 2,000 ml, bottle 2 from 4,000 ml) plays five bubbles of 5 to 10 that rise 250 over 1.3 s with up to 300 ms of stagger, and one surface ripple (1.7×, 0.75×, back, 0.8 s). The effect never grows.
- The day counter shows the number of distinct local days with at least one entry, is hidden until the first entry ever, and never resets. On the first entry of a day it ticks up and glows; the orb glows with it.
- A new day starts again with one blurred bottle; the counter keeps its number until that day's first entry.
- If Undo removes a day's only entry, the counter goes back down and the blur returns to its earlier level.
- The bottle's water level does not change.

## Facts

- The prototype keeps three blur layers: the room at the level for min(total, 2000), bottle 1 at the level for total (0 past 2,000), bottle 2 at the level for total − 2000 - source: `docs/monowater-design/reference/Beyond-2L.dc.html`, `renderVals`
- Bubbles play for bottle 1 when the total after a log is at least 2,000 and for bottle 2 when it is at least 4,000 - source: same file, `b1Fizz`, `b2Fizz`
- Bubble keyframes: opacity 0 → 0.95 at 15% → 0.8 at 85% → 0 while rising 250; ripple: scaleY 1 → 1.7 at 25% → 0.75 at 55% → 1 - source: same file, lines 20 to 23
- First-glass glow, counter: halo 5 (light white 50%, dark glow 16%) and blur 26 spread 6 (glow 65% light, 45% dark). Orb: halo 6 (white 40%, glow 18%) and blur 40 spread 10 (glow 60%, 40%) - source: `First-Glass.dc.html`, `First-Glass-Dark.dc.html`
- Entries already carry their local day, indexed, and the day is fixed at log time - source: `composeApp/src/commonMain/kotlin/com/bksd/mono/water/data/MonoWaterDatabase.kt`, `openspec/specs/water-logging/spec.md`
- The scene is one blurred layer today, with one bottle placed by `waterLayout` - source: `composeApp/src/commonMain/kotlin/com/bksd/mono/water/water/BottleScene.kt`
- The blur value is multiplied by 1.732 to turn a CSS blur into a Compose radius - source: same file

## Out of scope

- The sharp scene while pouring and the cap (change 4); with this change a pour does not touch the blur.
- Reminders, the counter's bell and its tap action (change 5).
- Blur fallback for Android 8 to 11 and the half-folded layout (change 6).
- Showing today's total as a number, history, a daily goal.
- Four-digit counts (D8).

## Deferred

- Four-digit day counts - settle before: it can occur
- Glow timing after seeing it on device (D3) - settle before: this change is archived
- Brief open questions 5, 8 and 9 - settle before: change 5, reminders
- Brief open question 11 - settle before: change 7, release
