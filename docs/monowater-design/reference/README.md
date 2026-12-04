# Reference screens

The HTML source of every artboard on the design canvas, copied on 2026-12-02.
They are reference material: read them for exact colours, sizes, gradients
and timings. Do not ship them and do not treat them as app code.

- Canvas: https://claude.ai/artifact/PoG54756r3dLZdjtZX9Fmp
- Spec that explains them: `docs/monowater-design-handoff.md`

How to read a file:
- Everything between `<x-dc>` and `</x-dc>` is the screen, with inline
  styles. Sizes are CSS px in a 390 × 844 frame (the cap boards are
  390 × 520 and show the bottle top at 1.6×).
- `{{name}}` is a value computed by the script at the bottom of the file.
- They need the canvas's own runtime (`support.js`), so they do not render
  if opened directly in a browser. Open the canvas link to see them.

Start with `Empty-Day.dc.html`. It is the playable prototype and its script
holds the gesture state machine, the pour rate, the cap timing and the blur
rule. The other phone screens are stills of one state each. Files ending in
`-Dark` are the graphite dark theme. `Empty-Day-Dark-B.dc.html` is a navy
alternative that was not chosen. `canvas.json` lists each board's title and
position on the canvas.
