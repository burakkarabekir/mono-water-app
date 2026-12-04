# Design

No Public API section: the app publishes nothing.

## Context

- Architecture is domain / data / `water` (MVI on AppState), see `AGENTS.md`. This change adds reading to a domain that so far only writes.
- `BottleScene` draws room and one bottle in a single blurred layer; `waterLayout` returns one bottle placement.
- The prototype's logic for this change is in `Beyond-2L.dc.html` (`renderVals` and the keyframes); values are read from there, not repeated here.

## Goals / Non-Goals

**Goals:**
- Everything on screen derives from two observed numbers (today's total, logged-day count) plus one-shot triggers, so Undo and day changes need no special cases.
- The rules (blur levels, bottle count, who bubbles, glow) are pure functions tested without a device.
- First-launch screenshots stay pixel-identical.

**Non-Goals:**
- Changing the entries table.
- The pour's sharp scene and the cap.

## Decisions

### 1. Domain

```kotlin
interface EntryStore {            // existing, extended
    fun totalForDay(day: String): Flow<Int>
    fun loggedDayCount(): Flow<Int>
}

fun interface TodaySource { fun today(): Flow<String> }   // emits the local day, again at each change

data class DayProgress(val totalMl: Int, val loggedDays: Int)

fun sceneFor(totalMl: Int): SceneProgress   // pure
```

`SceneProgress(roomBlur, bottles: List<BottleProgress(blur)>)` encodes the three-layer rule: one bottle up to 2,000 with room and bottle at the same level; above it, room and bottle 1 at 0 and bottle 2 at the level for `total − 2000`. `bubbling(totalAfterLog): Set<Int>` returns the bottles that play (1 from 2,000, 2 from 4,000). `BLUR_REFERENCE_ML = 2000` and `EMPTY_BLUR = 18` live here once (DRY: `MonoWaterDimens.sceneBlurEmpty` is removed in favour of it).

`EntryStore.add` already returns the entry id; whether a log was the first of its day is decided in the store producer by comparing the observed total before the log with 0, so no new write contract is needed.

### 2. Data

- `EntryDao` gains `SELECT COALESCE(SUM(amount_ml), 0) FROM entries WHERE day = :day` and `SELECT COUNT(DISTINCT day) FROM entries`, both returning `Flow`; Room re-emits after insert and delete. No schema change, so the exported schema stays at version 1.
- `ClockTodaySource(now, zone, dispatcherProvider)`: emits `localDay(now(), zone())`, then delays until the next local midnight plus one second and emits again, forever. It is collected only while the screen's state is active, and the root restarts collection on foreground (decision 5), which also covers a time-zone or clock change while in the background.
- `MonoWaterDependencies` gains `todaySource`.

### 3. State (MVI)

`produceWaterState` additionally:

- collects `today`, then `totalForDay(today)` and `loggedDayCount()` (re-keyed on `today`);
- derives `scene = sceneFor(total)` and `dayCount = loggedDays.takeIf { it > 0 }`;
- on a successful `Log` effect: if the total before it was 0, starts the glow (`glowToken++`); computes `bubbling(total + amount)` and, when not empty, sets `bubbles = BubbleBurst(token++, bottles)`. Undo sets neither.

`WaterUiState` replaces `sceneBlur` with `scene: SceneProgress` and gains `glowToken: Int` and `bubbles: BubbleBurst?`. No intent is added: this change only reacts to existing ones.

### 4. Layout

`waterLayout(window, insets, bottleCount)` returns `bottles: List<BottlePlacement(scale, baseCenter)>` instead of one placement. For two bottles each is at `0.72 × s` and shifted by `±84 × s` from the single bottle's base centre, where `s` is the single-bottle scale of that arrangement (D5); the floor line stays where the single bottle puts it. In the short arrangement the pair is clamped to stay inside the bottle's area. Unit tests cover tall, short and wide with two bottles.

### 5. Scene and controls

- `BottleScene(scene, placements, floorY, bubbles, backdrop)`: the room is one blurred layer; each bottle (with its floor shadow) is its own layer with its own blur, so levels can differ. Blur values animate with `tween(400, FastOutLinearIn-like ease-out)`; positions and scales animate with a spring matching the prototype's 700 ms (`Tokens.motion.slowSpatial`). Bottle 2 enters from `+260 × s` with alpha 0 → 1 over 400 ms and leaves the same way. With reduced motion positions snap and the layer cross-fades (D7).
- `Bottle(capPose, burstToken)`: on a new token it plays five bubbles (sizes 5 to 10, fixed start positions near the water's bottom, staggered up to 300 ms, rising 250 over 1.3 s with the keyframe alphas) and one surface ripple, drawn in the existing canvas from a single `Animatable` progress. Not started with reduced motion.
- `Orb(glowToken)` and `DayCounter(count, glowToken)`: a glow layer drawn behind the control (halo ring plus radial glow from the handoff's values), its alpha driven by one keyframed animation 200 / 1,000 / 600 ms restarted on a new token. The glow shares one small composable-free helper (`Modifier.firstGlassGlow(token, halo, glow)`) so the two controls do not duplicate it.
- `WaterRoot` observes the lifecycle (`LifecycleResumeEffect`) and re-keys the `today` collection on resume.
- **expect/actual**: none; the lifecycle API is Compose Multiplatform's.

### 6. Tests

- Unit: `sceneFor` at 0, 750, 2,000, 2,250, 3,000, 4,000 and 4,500; `bubbling` at 1,500, 2,000, 3,000 and 4,250; next-midnight computation in two zones including a daylight-saving day; `waterLayout` with two bottles in three windows.
- State (`transformTest` with fakes): blur level after logs and after Undo; counter hidden at 0, 1 after the first log, unchanged by a second, back to hidden after undoing a day's only entry; glow token only on the first glass; bubble bottles at each threshold; none on Undo; a day change resets to one blurred bottle and keeps the count.
- `*DeviceTest`: the two queries, including re-emission after insert and delete and a three-day data set with a gap.
- `*UiTest`: counter appears after a tap; the scene differs between 0 and 2,000 ml; reduced motion plays no bubbles (two frames equal).
- Screenshots: `Partway` (750 ml, counter 13), `Busy day` (2,000 ml), two bottles at 2,500 and 4,000 in light and dark, two bottles in short and wide windows, the glow at its peak on both controls. Existing baselines unchanged.

### Changed during apply

- **Existing baselines changed.** The goal of pixel-identical first-launch frames was not met: every blurred frame differs slightly because the room and the bottle are now blurred as separate layers. The 13 affected baselines were re-recorded after checking them by eye; the sharp frames are unchanged.
- **One new intent after all.** `WaterIntent.Resumed` (sent from `WaterRoot` on resume) re-reads the day; the design had said no intent would be added.
- **Scene values, not the object.** `BottleScene` takes plain blur values and a two-bottle flag, because the stability gate does not infer the domain's `SceneProgress` as stable and the domain stays free of Compose annotations.
- **First glass is decided before the insert** from the observed total plus amounts still being saved, so two immediate taps glow once.
- **Floor shadow** moved into `Bottle`, so each bottle carries its own.
- **Reduced-motion cross-fade** fades the bottle layer out and in (200 ms each) around the change.
- **UI tests** for this change are the state tests and screenshots; no extra `*UiTest` was added beyond the existing ones, which now run with the day source.
- **Screenshots are cropped at 768 high** by the test window, so the feedback line is cut off in tall frames. Known since `add-app-shell`; not fixed here.
- **Frame pacing** was not measured; the emulator run looked smooth by eye only.

## Risks / Trade-offs

- [Three blurred layers cost more than one, and they animate] → Bottle layers are small; measure on the emulator and a real phone; if frames drop, blur the bottles at reduced resolution before considering fewer layers.
- [Per-layer blur softens each bottle's edge against a sharp room, unlike one merged blur] → This is what the prototype does past 2 litres; below 2 litres room and bottle share one level, so the merged look is kept by giving them the same value.
- [The "first of the day" test compares against an observed total that may lag a fast double tap] → The producer handles intents in order and awaits the insert before the next log; covered by a state test with two immediate taps.
- [Midnight timer drift or a changed clock] → Re-evaluated on every resume and after each emission.
- [Glow and bubble timings are untested on device] → D3 is tuned before archiving.
- [Short-window pair may be very small] → Accepted in D5; screenshots shown to Burak.

## Open Questions

- Whether bubbles should also play when the app is opened on an already sharp bottle: the specs say only after a log; revisit only if Burak asks.
