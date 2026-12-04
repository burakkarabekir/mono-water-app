# Proposal

## Why

The handoff's colours were estimates and its accessibility list was only partly built. Measuring found three light-theme texts under 4.5:1, a wrong singular ("1 days logged"), and an orb that a keyboard cannot reach.

## What Changes

- Light theme: darker secondary text and a darker accent for text.
- "1 day logged" in English.
- The orb offers "Increase by 50 ml" and "Decrease by 50 ml" as screen-reader actions.
- The bottle, counter, orb, arrows and Undo take keyboard focus, show a focus ring, and act on Enter or Space.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `water-screen`: new requirements for text contrast, screen-reader labels and keyboard operation.

## Impact

- `theme`: one changed colour, one new colour. `water`: two small modifiers, labels. Screenshot baselines with secondary or accent text change.
