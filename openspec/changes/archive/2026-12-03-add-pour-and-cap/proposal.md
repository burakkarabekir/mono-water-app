# Proposal

## Why

Pouring already logs, but nothing on screen or in the hand says so: the brief's "one satisfying gesture" is still flat. The design gives the pour a sharp scene and an unscrewing cap, and gives every gesture a haptic. This is step 4 of the brief's suggested order and covers technical risk 5 (haptics).

## What Changes

- While pouring, and until the cap is back on, the whole scene is sharp; the blur returns afterwards.
- The newest bottle's cap unscrews and lifts off when a pour starts and screws back on at release, including the quick-release case.
- With reduced motion the cap cross-fades instead of moving.
- Haptics: a tick per 50 ml step while swiping, a firm tap for a tap log, two soft taps for the first glass of a day, and a soft hum while pouring where the phone supports it.
- New dependency: bksd `:haptics` (bksd change `add-haptics`, applied first) and its testing artifact in tests.

## Capabilities

### New Capabilities

- `pouring`: what the scene and the cap do during and after a pour.
- `touch-feedback`: which gestures give which haptic.

### Modified Capabilities

- `water-screen`: the Bottle scene requirement no longer says the cap is always closed.

## Impact

- `domain`: a `WaterHaptics` contract. `data`: its implementation over bksd `Haptics`. Composition root: creates bksd haptics per platform.
- `water`: the producer drives a cap timeline and haptic calls; `WaterUiState` gains the cap's pose, which bottle it is on, and a sharp flag; `BottleCap` animates between poses; `BottleScene` applies sharpness to every layer.
- `settings.gradle.kts`: substitutions for `bksd-haptics` and `bksd-haptics-testing`.
- Android: the merged manifest gains the VIBRATE permission from bksd.
- Existing screenshots must stay unchanged.
