# Decisions: add-blur-fallback

The polish step's first leftover: on Android 8 to 11 the scene blur does nothing, so the bottle is always sharp. Burak allowed the Android 11 emulator image on 2026-12-03 so this could be built and checked.

## Summary

On Android 8 to 11 the room and the bottles are drawn twice, sharp and soft, and cross-faded. The soft copy is drawn at low resolution and stretched, which the graphics card smooths.

## Decisions

### D1 - How the scene is blurred without blur
- **Question**: The handoff says to render the scene once blurred and once sharp and cross-fade. How is the blurred one made on a system with no blur?
- **Decision**: Draw it into a small layer (one cell per 1.2 blur radii) and stretch it back in two steps. Claude's choice.
- **Alternatives**: A software blur of a captured bitmap every frame (slow, and the bottle's water moves); a pre-drawn blurred picture (cannot follow the water level).
- **Why**: It runs on the graphics card on every supported Android version and measured 5 ms a frame on the emulator.
- **Depends on**: -

### D2 - What the cross-fade follows
- **Question**: The handoff cross-fades "by the blur fraction". The day's blur falls from 18 to 0; is a half-blurred day a half-faded mix?
- **Decision**: No. The soft copy is drawn at the day's own blur, and the cross-fade runs only when the scene turns sharp or soft again. Claude's choice.
- **Alternatives**: One copy at blur 18 mixed with the sharp one by the day's fraction (a sharp outline with a haze over it).
- **Why**: A mix reads as a ghost image, not as less blur.
- **Depends on**: D1

### Assumptions (Claude's)

- Android 12 and later, and iOS, are untouched and keep real blur.
- The frosted glass of the orb and the counter already falls back in bksd and is not changed.

## Facts

- `Modifier.blur` does nothing below Android 12 - source: Android 11 emulator, before this change
- Handoff section 11, "Scene blur" - source: `docs/monowater-design-handoff.md`

## Out of scope

- Android 8 to 10 were not run; only the Android 11 image was installed.

## Deferred

- A check on a real Android 8 to 11 phone - settle before: release
