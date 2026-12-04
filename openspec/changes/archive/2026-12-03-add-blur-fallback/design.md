# Design

## Context

`BottleScene` blurred the room and each bottle with `Modifier.blur`, which needs Android 12.

## Goals / Non-Goals

- Goal: a resting scene on Android 8 to 11 that looks close to the blurred one, and the same sharp scene.
- Non-goal: changing anything where real blur exists.

## Decisions

- `Blurred(radius, restRadius)` wraps each blurred piece. With `LocalNativeBlur` true it applies `Modifier.blur`. Otherwise it composes its content twice: sharp, and inside two nested `LowResolution` layers, with alphas `1 - radius / restRadius` and `radius / restRadius`.
- `LowResolution(factor)` lays its content out at full size, draws it scaled down into an offscreen layer of `size / factor` and stretches that layer back. Layout stays at full size so nothing snaps to the coarse grid. The outer stage has factor 3 and only smooths the stretch.
- Both copies sit in a layer larger than the bottle (`fadeLayer`, 80 dp) so the shadow below the bottle is not cut while fading.
- `LocalNativeBlur` defaults to `platformBlurs` (`expect`): the Android version check, true on iOS. Tests set it.

## Risks / Trade-offs

- The bottle is composed twice on old Android. The hidden copy is not drawn.
- The iOS test renderer does not rasterise the small layer, so no screenshot can show the soft copy. It is checked on the Android 11 emulator.
