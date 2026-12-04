# Design

No Public API section: the app publishes nothing.

## Context

- MVI on AppState: `produceWaterState` already owns gesture state and timers; `reduceOrb` is pure. See `AGENTS.md`.
- `BottleScene` takes plain blur values, a two-bottle flag and one `capPose` for every bottle; `BottleCap` renders a pose without animating.
- bksd `:haptics` (change `add-haptics`) provides `Haptics` and `FakeHaptics`; this change cannot be applied before it.

## Goals / Non-Goals

**Goals:**
- The cap's timeline and the haptic calls are decided in the producer and tested with virtual time; composables only animate towards what state says.
- The domain names what the app wants to feel, not how a phone vibrates (dependency inversion).

**Non-Goals:**
- Changing the reducer's gesture rules.
- Tuning haptic feel beyond choosing among bksd's named effects.

## Decisions

### 1. Domain contract and adapter

```kotlin
// domain
interface WaterHaptics {
    fun step()          // one amount step while swiping
    fun logged()        // a tap log saved, not the first of its day
    suspend fun firstGlass()   // two soft taps 120 ms apart
    fun pourStarted()
    fun pourStopped()
}

// data
class BksdWaterHaptics(private val haptics: Haptics) : WaterHaptics
```

`BksdWaterHaptics` maps `step` to `Tick`, `logged` to `FirmTap`, `firstGlass` to `SoftTap`, a 120 ms delay, `SoftTap`, and pour start and stop to `startHum` and `stopHum` (a no-op where unsupported, D2). `MonoWaterDependencies` gains `haptics: WaterHaptics`; each platform's composition root creates bksd's `haptics(context)` or `haptics()`.

### 2. State

`produceWaterState` adds:

- **Cap timeline.** A `remember`ed `capPose` and `capOpen` flag, driven by effects keyed on `pouring`:
  - pour starts: `capOpen = true`, pose `Raised`; after 430 ms, still pouring, pose `Off`. The bottle whose cap moves is fixed at that moment (`capOnSecond = scene.bottleCount == 2`).
  - pour ends (release or cancel): from `Off`, pose `Raised`, after 370 ms `Closed`, and `capOpen = false` 800 ms after the end; from `Raised`, pose `Closed` and `capOpen = false` after 430 ms.
  The four numbers are named constants next to the existing gesture constants.
- **Sharpness.** `sharp = pouring || capOpen`. The state exposes `scene` unchanged plus `sceneSharp`, and `WaterScreen` passes zero blurs when it is set, so `sceneFor` stays the single rule for progress.
- **Haptics.** In `apply`: on `SetAmount` during a drag, when the amount actually changes, `haptics.step()`; on a successful `Log`, `firstGlass()` if the total before was 0, else `logged()` for a tap and nothing for a pour. Keyed on pouring-and-counting: `pourStarted()` when the pour starts, `pourStopped()` when it ends or the amount reaches 500.

`WaterUiState` gains `capPose`, `capOnSecond` and `sceneSharp`. No new intent.

### 3. Scene and cap

- `BottleScene` takes `capPose` and `capOnSecond`, giving the moving pose to one bottle and `Closed` to the other, and takes the sharp flag as blur values of 0 (animated by the existing 400 ms blur tween).
- `BottleCap(pose)` animates between poses instead of jumping: translation and rotation with `tween(420, standard)` for closed ↔ raised and a spring matching 360 ms (`Tokens.motion.defaultSpatial`) for raised ↔ off; the ridge offset with `tween(420, standard)`. With reduced motion (D4) translation, rotation and ridges do not change and the cap's alpha animates to 0 for any pose other than `Closed` and back, over 200 ms.
- The cap is already its own layer above the bottle; the lifted cap may leave the bottle's box, which the unbounded bottle layer allows.
- **expect/actual**: none in the app; the platform split lives in bksd.

### 4. Tests

- State (`transformTest`, fakes, `FakeHaptics` through `BksdWaterHaptics` and a recording `WaterHaptics`): cap poses at 0, 420, 430 and 800 ms of a pour; release from off (poses at +0, +370, sharp until +800); quick release at 200 ms (closed, sharp until +430); cancel; release at 0 ml; cap on the second bottle at 2,500 ml; sharp flag on and off; two ticks for two steps and none past the limit or for arrows; firm tap on a second glass; two soft taps and no firm tap on a first glass by tap and by pour; none on a failed save; hum start and stop at release, at cancel and at 500 ml.
- Unit: `BksdWaterHaptics` mapping, including the 120 ms gap, against `FakeHaptics`.
- `*UiTest`: holding the orb makes the scene differ from the blurred frame and the cap's pixels move; with reduced motion the cap region changes without the cap's shape appearing elsewhere.
- Screenshots: pouring at 500 ml of progress with the cap off in light and dark (compared with `Pouring.dc.html` and `Cap-Open.dc.html`), cap raised (`Cap-Unscrewing.dc.html`), and pouring with two bottles. Existing baselines unchanged.

### Changed during apply

- **bksd's test fake could not be used at first, and now is.** (Fixed in bksd by `unique-testing-project-identity`; the mapping test uses `FakeHaptics` again.) Original note: `bksd-haptics-testing` cannot be resolved from this composite build: bksd's `:foundation:testing` and `:haptics:testing` are both Gradle projects named `testing` and collide. The mapping test uses a local recording `Haptics`; the state tests use a recording `WaterHaptics`. The naming clash is a bksd issue to fix there.
- **Hum start and stop are called in the intent dispatcher**, not from an effect, so the hum stops before the first-glass taps play, as the spec requires.
- **One tick per change of amount.** A single move event that jumps several steps gives one tick, not one per step crossed.
- **Cap animation** uses one transition with a spring (damping 0.7, stiffness 300) for lifting off and seating and a 420 ms tween for the twist; tuned by eye against screenshots only.
- **No extra UI tests**; the timeline and haptics are covered by state tests, and the cap by five new screenshots (off in light and dark, raised, two bottles, reduced motion).
- **Emulator evidence:** the vibrator log shows, from this app, a 1,000 ms step at amplitude 0.16 during a pour, two `CLICK(scale=0.50)` for the first glass, `CLICK(scale=1.00)` for the next tap and `TICK` per step while swiping. The APK lists `VIBRATE`.
- **iOS** was built and tested on the simulator but not exercised by hand.

## Risks / Trade-offs

- [bksd `:haptics` is not applied yet] → Task 1.1 checks for it and stops otherwise.
- [Haptic feel cannot be verified on the emulator or simulator] → Tested by calls; real feel is listed as unverified until Burak tries it on phones, and the assumptions in decisions.md are confirmed then.
- [Cap animation specs approximate the prototype's cubic-bezier stand-ins] → Springs tuned by eye against `Cap-Play` on the canvas; durations are exact.
- [A tick per step during a fast swipe may feel like a buzz] → Kept as designed; raised with Burak when he feels it.
- [Blur to sharp on three layers at once is the heaviest animation so far] → Measured on the emulator and reported; same mitigation as in `add-day-and-blur`.

## Open Questions

- None that change the tasks.
