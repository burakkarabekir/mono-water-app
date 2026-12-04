# Proposal

## Why

A mistaken log can be undone for 4 seconds; after that there is no way to correct a day. Burak designed a reset on the canvas (option C) and marked it chosen.

## What Changes

- With entries today, the amount gains a Reset stop one step below 50 ml, reached by swiping down or the down arrow.
- At the stop the orb shows a reset icon and "Reset today"; tapping removes today's entries, returns to the usual amount and offers Undo for 4 seconds.
- The scene, day counter and reminders follow automatically.
- New English and Turkish strings.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `water-logging`: the swipe and arrow requirements gain the Reset stop; new requirements for the stop and for resetting.

## Impact

- `domain`: `EntryStore.removeDay` and `restore`; the reducer takes "today has entries". `data`: three DAO statements, no schema change.
- `water`: reset feedback, orb content at the stop, a reset icon.
