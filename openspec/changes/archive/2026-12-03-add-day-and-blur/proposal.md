# Proposal

## Why

Logging works, but the screen does not answer it: the bottle stays blurred and the day counter never shows. The clearing bottle and the counter are the app's whole feedback loop (brief, "Decided": the bottle clears a little with every glass; the counter counts days logged). This is step 3 of the brief's suggested order and settles open questions 2 and 13.

## What Changes

- The scene's blur follows today's total: 18 at nothing, sharp at 2 litres, animated over 400 ms, also after Undo and across a day change.
- The day counter appears after the first entry ever and shows the number of days with at least one entry.
- The first glass of a day makes the orb and the counter glow (200 ms in, 1 s hold, 600 ms out).
- Past 2 litres a second bottle slides in beside the first and clears over the next 2 litres; Undo back to 2 litres or less sends it away again.
- Every log sends bubbles and a surface ripple through each sharp bottle.
- Two bottles work in every window arrangement and in dark.
- With reduced motion: no bubbles or ripple, bottles cross-fade, blur and glow fade.
- The day changes at local midnight while the app is open and when it returns to the foreground.

## Capabilities

### New Capabilities

- `day-progress`: how the day's logged total and the history of logged days show on screen: blur level, second bottle, bubbles, day count and the first-glass moment.

### Modified Capabilities

- `water-screen`: the Bottle scene requirement no longer fixes the blur at 18 and allows two bottles; the Day counter appearance requirement gains when it is shown and its glow.

## Impact

- `domain`: read contracts for today's total and the number of logged days, and a "today" source that changes at midnight.
- `data`: two queries on the existing table (no schema change), exposed as flows.
- `water`: state gains bottles, day count, glow and a bubble trigger; `waterLayout` places two bottles; `BottleScene` becomes room plus per-bottle blur layers; `Bottle` gains bubbles and ripple; `Orb` and `DayCounter` gain a glow.
- No new dependency. No bksd change.
- Existing first-launch screenshots must stay unchanged.
