# Proposal

## Why

The app shows progress only as a clearing scene, so there is no way to see today's total. Burak designed a scale on the bottle that appears on demand and after each add.

## What Changes

- The bottle can be pressed and held: the scene sharpens and a 0 to 2 L scale with a marker and today's total appears until release.
- The same scale shows for 2 seconds after water is added.
- Past 2 litres the scale is on the second bottle, labelled 3 L and 4 L.
- The bottle is a button for screen readers and keyboards, labelled with today's total.
- New English and Turkish strings.

## Capabilities

### New Capabilities

- `total-scale`: when the scale shows, what it shows, and how the bottle is operated.

### Modified Capabilities

- `water-screen`: the bottle scene is also sharp while the scale shows.
- `pouring`: after a pour that saved an entry, the scene stays sharp until the scale hides.

## Impact

- `domain`: a pure `scaleFor(totalMl)` rule. No storage change.
- `water`: three intents, two state fields, a `TotalScale` drawing, a `BottleButton` hit area, the layout's right-hand limit for the marker text.
