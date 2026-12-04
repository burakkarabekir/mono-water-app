# Decisions: add-total-scale

Burak added a playable board to the canvas on 2026-12-03 ("Total scale · Play (add water, or hold the bottle)") and asked for it to be built. The behaviour is read from that board; four points the board does not cover were asked.

## Summary

The bottle becomes something you can hold. While it is held, and for 2 seconds after water is added, the scene comes into focus and a measuring scale with today's total appears on the bottle.

## Decisions

### D1 - Past 2 litres
- **Question**: The board has one bottle and pins the marker at 2 L. What does the scale do with two bottles?
- **Decision**: It moves to the filling (second) bottle and counts that bottle's own 2 litres, labelled 3 L and 4 L. The marker text still shows the day's total.
- **Alternatives**: Stay on the first bottle with the marker pinned at 2 L; no scale past 2 L.
- **Why**: Burak's choice.
- **Depends on**: -

### D2 - Undo and Reset
- **Question**: Does the scale also appear when the total goes down?
- **Decision**: No. It appears after a tap or pour is added, and while the bottle is held.
- **Alternatives**: On every change of the total.
- **Why**: Burak's choice; matches the board.
- **Depends on**: -

### D3 - Dark theme
- **Question**: There is no dark board for the scale.
- **Decision**: Derive from the graphite theme: ticks in the main text colour at 40%, labels in the secondary text colour, marker line in the accent, marker text in the main text colour.
- **Alternatives**: Leave the scale out of dark mode until a board exists.
- **Why**: Burak's choice.
- **Depends on**: -

### Assumptions (Claude's, where the board is silent)

- Past 4 litres the marker stays at the top of the second bottle's scale.
- With two bottles, holding either bottle shows the scale.
- Holding the bottle gives no haptic.
- The scale's lines follow the bottle's size; its text keeps its own size so it stays readable on a small bottle.
- When the marker's text does not fit between the bottle and the edge of the window (or the orb, in the short arrangement), it is drawn inside the bottle, ending just left of the ticks, and a litre label it would cover is hidden.
- Thousands are grouped the way the language does: "1,250 ml" in English, "1.250 ml" in Turkish. Turkish label: "Bugün: 1.250 ml".
- With reduce motion on, the scale still fades and the marker jumps to its place.
- A screen reader reaches the bottle first, before the day counter, as in the board's order.

### Read from the board (not asked)

- Ticks every 250 ml from 0 to 2 L, long (20) at each half litre and short (12) between, 1.5 thick, right-aligned 12 inside the bottle's right edge; 0 ml sits 448 below the bottle's top and each 250 ml is 35.5.
- "1 L" and "2 L" in 11 / 12 medium, right-aligned 5 left of the long ticks.
- Marker: a 14 × 2 accent line starting 8 left of the bottle's right edge, a gap of 4, then the total in 15 / 22 semibold; it moves over 400 ms with a slight overshoot.
- The scale fades over 300 ms. While it shows, the whole scene is sharp.
- Pressing the bottle shows the scale until release. After an add it shows for 2 seconds. Activating the bottle from a keyboard or screen reader shows it for 2 seconds.
- The bottle is a button labelled "Today: 1,250 ml".

## Facts

- The logic is in `add`, `peekDown`, `peekUp`, `peekKey` and `renderVals` of the board - source: `docs/monowater-design/reference-scale/project/Total-Scale.dc.html`
- The handoff called the bottle decorative and hidden from screen readers; this board replaces that - source: `docs/monowater-design-handoff.md` section 10
- The sharp scene while pouring already goes through one flag in the screen state - source: `ProduceWaterState.kt`

## Out of scope

- Ounces. A goal line. Any number on the screen while the scale is hidden.

## Deferred

- Burak's check of the eight assumptions - settle before: release
