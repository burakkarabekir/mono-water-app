# Decisions: add-large-text-support

Decided by Claude on 2026-12-03 under Burak's overnight instruction to proceed alone where things are clear. This is the one part of the brief's "accessibility and polish" step that the handoff specifies fully; the rest of that step is listed under Deferred.

## Summary

With the system's text size turned up, the amount in the orb and the number in the day counter grow only as far as their circles allow, and the feedback line grows freely.

## Decisions

### D1 - Limits
- **Question**: How far do the texts in fixed circles scale?
- **Decision**: The orb's amount, unit and "Reset today" follow the system text size up to 1.3 times; the day counter's number up to 1.15 times. The feedback line follows it fully and grows downward.
- **Alternatives**: No scaling at all in the circles; shrinking the circles' content to fit.
- **Why**: The handoff: "Cap their scaling so they do not clip, and let the feedback line grow." The two limits are the largest that keep "500" and a three-digit count inside their circles.
- **Depends on**: -

## Facts

- Already in place from earlier changes: labels for the orb, arrows, counter and Undo; the scene, bottle, cap and hint ring hidden from screen readers; the feedback line announced politely; 44 touch targets - source: `composeApp/src/commonMain/kotlin/com/bksd/mono/water/water/`
- The orb's inner circle is 116 and the counter 44 - source: `docs/monowater-design-handoff.md`, section 3

## Out of scope

- Everything under Deferred.

## Deferred

- Blur fallback for Android 8 to 11 (needs a way to blur without the system effect, and a device or image to check it on) - settle before: release
- Half-folded layout with Jetpack WindowManager (approved by Burak; needs a foldable emulator to verify) - settle before: release
- Measuring text contrast on device, including the hint ring over the floor shadow - settle before: release
- Screen-reader actions on the orb for increase and decrease (the arrow buttons already cover them) and a pass with TalkBack and VoiceOver - settle before: release
