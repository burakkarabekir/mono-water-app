# Proposal

## Why

People who turn the system text size up should still be able to read the amount and the count without them spilling out of their circles. The handoff states the rule; it had not been built.

## What Changes

- The orb's text scales with the system setting up to 1.3 times, the day counter's up to 1.15 times.
- The feedback line scales fully and grows downward instead of clipping.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `water-screen`: a new requirement for large text.

## Impact

- `Orb`, `DayCounter`, `FeedbackLine` and one small helper composable. No dependency, no data change.
