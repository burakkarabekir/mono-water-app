# Proposal

## Why

Burak designed live water for the orb so the control feels like it holds liquid.

## What Changes

- The orb's water has two moving waves on its surface in place of the flat edge.
- It rocks while dragging or pouring and sloshes once after a release or an arrow press.
- The level change is slower at rest (700 ms) and follows the pour closely (120 ms).

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `water-screen`: a new requirement for the orb's water.

## Impact

- `water`: a new `OrbWater` drawing, a slosh effect in the reducer, one state field. Every screenshot showing the orb changes.
