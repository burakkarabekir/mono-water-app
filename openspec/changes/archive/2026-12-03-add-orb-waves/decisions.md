# Decisions: add-orb-waves

Burak added a playable board on 2026-12-03 ("Orb water waves · Play (use the arrows, or hold to pour)") and described it as a filling animation for the bottle and its water. The canvas holds only the orb board, so he was asked.

## Summary

The water inside the orb gets a moving wavy surface, rocks while the orb is dragged or poured, and sloshes once after the amount changes.

## Decisions

### D1 - The bottle
- **Question**: No board animates the big bottle. Build what?
- **Decision**: Orb waves only. The bottle stays as it is.
- **Alternatives**: The same waves in the bottle; a bottle that fills with the total; wait for a bottle board.
- **Why**: Burak's choice.
- **Depends on**: -

### Assumptions (Claude's, where the board is silent)

- Dark theme: the same motion with the graphite orb's water colours.
- At the Reset stop there is no water and so no waves.
- A cancelled touch does not slosh (the board bumps only on release and on the arrows).

### Read from the board (not asked)

- Two waves along the surface, wavelength 154 and 2 high: the front one with a white 1.5 line moves left once every 3.2 s, the back one at 55% moves right once every 4.6 s. The flat white edge is gone.
- The level changes over 700 ms with ease-out, or 120 ms linear while pouring.
- While dragging or pouring the water rocks between -2.5° and 2.5° every 2.2 s, pivoting at the middle of its surface.
- After a pour or drag is released and after each arrow press, the water sloshes once over 1.4 s: -5°, 3.5°, -1.8°, 0.8°, 0. A tap that adds does not slosh.
- With reduce motion on: no waves moving, no rock, no slosh; the level still changes.

## Facts

- The keyframes and `sloshClass`, `waterBoxH`, `waterDur` are in the board - source: `docs/monowater-design/reference-waves/project/Orb-Waves.dc.html`

## Out of scope

- Any change to the bottle or its water.

## Deferred

- A bottle fill animation, if Burak designs one - settle before: release
