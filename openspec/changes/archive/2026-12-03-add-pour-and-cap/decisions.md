# Decisions: add-pour-and-cap

Confirmed with Burak on 2026-12-03.

## Summary

Pouring gets its visuals and the app gets touch feedback. While a pour runs the whole scene is sharp and the newest bottle's cap unscrews and lifts off; at release it screws back on and the blur returns. Swiping ticks per step, a tap log gives a firm tap, the first glass of a day gives two soft taps, and pouring hums softly on phones that can. Haptics come from a new bksd module planned alongside this change.

## Decisions

### D1 - Where haptics code lives
- **Question**: Where does the haptics code live?
- **Decision**: A new bksd module now (`:haptics`, bksd change `add-haptics`), applied and released before this change.
- **Alternatives**: In the app until a second app needs it (recommended).
- **Why**: It is shared code across apps.
- **Depends on**: -

### D2 - Pour hum on phones without soft vibration
- **Question**: What do phones do that can only vibrate at full strength?
- **Decision**: No hum there.
- **Alternatives**: A light tick every 50 ml poured.
- **Why**: Silence is better than a harsh buzz.
- **Depends on**: D1

### D3 - First-glass haptic
- **Question**: What is the "soft pattern" for the first glass of a day (not designed)?
- **Decision**: Two soft taps about 120 ms apart, replacing the firm tap for that one log, in time with the glow.
- **Alternatives**: A soft rise; the same firm tap as any log.
- **Why**: -
- **Depends on**: D1

### D4 - Cap with reduced motion
- **Question**: How does the cap behave with the system's reduce-motion setting on?
- **Decision**: It cross-fades: fades out when the pour starts and back in at release, with the same timing windows; the blur fades without the cap moving.
- **Alternatives**: The cap never moves with reduced motion.
- **Why**: The handoff's suggestion.
- **Depends on**: -

### Assumptions I made where the design is silent (to be corrected by Burak if wrong)

- The hum stops when the pour reaches 500 ml and waits, since nothing is being added any more.
- The arrows give no tick; the design names a tick only for swiping.
- A pour's release gives no tap of its own; the hum ending is the feedback. If that pour was the first glass of the day, the two soft taps still play.
- A failed save gives no haptic.

### Confirmed from the brief, the handoff and the prototype (not asked again)

- While pouring, and until the cap is back on, every layer of the scene is sharp; changes fade over 400 ms.
- Cap poses: closed; raised (up 12, ridges slid 72); off (right 62, up 66, rotated 22°).
- Pour starts: closed to raised over 420 ms (standard easing), and 430 ms after the start, raised to off over 360 ms (spring).
- Release with the cap off: off to raised over 360 ms (spring), 370 ms later raised to closed over 420 ms (standard); the scene stays sharp for 800 ms after release.
- Release while the cap is still raised: straight to closed over 420 ms; the scene stays sharp for 430 ms after release.
- With two bottles, the cap that moves is the newest bottle's.
- Haptics: a light tick per 50 ml step while swiping; a firm tap for a log by tap; a soft continuous hum while pouring; a soft pattern for the first glass of the day.
- A pour released at 0 ml logs nothing; the cap still closes.

### Archived before Burak's review

On 2026-12-03 Burak went to sleep and said: "keep working on the plan and finalize the app ... do it yourself if everything is clear". This change was archived on that instruction. The haptic assumptions above and the look of the cap remain his to confirm or correct.

## Facts

- The state producer already tracks pressed, dragging and pouring, and the scene takes a `capPose` that is always `Closed` today - source: `composeApp/src/commonMain/kotlin/com/bksd/mono/water/water/ProduceWaterState.kt`, `BottleScene.kt`
- `BottleCap` draws all three poses statically with no animation between them - source: `composeApp/src/commonMain/kotlin/com/bksd/mono/water/water/BottleCap.kt`
- The cap timings above are the in-app ones; the cap boards use slower ones for show - source: `docs/monowater-design-handoff.md`, section 7; `Empty-Day.dc.html` lines 115 to 137
- The planned bksd API: `Haptics.play(HapticEffect.Tick | SoftTap | FirmTap)`, `startHum()`, `stopHum()`, `supportsHum`, and `FakeHaptics` - source: `../bksd/openspec/changes/add-haptics/design.md`

## Out of scope

- Any haptics beyond the four moments above.
- A setting to turn haptics off; the system's setting applies.
- Sound.
- Screen-reader announcements for pouring (change 6).

## Deferred

- How the haptics feel on real phones, and whether the assumptions above hold - settle before: this change is archived
- Brief open questions 5, 8 and 9 - settle before: change 5, reminders
- Brief open question 11 - settle before: change 7, release
