# Water app v1: design handoff

Developer spec for the single screen, its states, gestures and motion, and
the reminder notification. Scope and rules are in
`docs/monowater-v1-brief.md`. Every number here was read from the final
artboards on 2026-12-02.

- Reference sources: `docs/monowater-design/reference/` (one HTML file per
  artboard; file names are used below).
- Canvas: https://claude.ai/artifact/PoG54756r3dLZdjtZX9Fmp
- When this spec and a reference file disagree, the reference file wins.
  When the reference is silent, ask; do not guess.

The design was approved by looking at the canvas. The implementation notes
in section 11 are advice that has not been tested on a device.

## 1. Overview

One screen. A water bottle fills the background. A round glass control (the
"orb") sits at the bottom centre and a small day counter sits top right.
Nothing else is on screen at rest.

The user logs water on the orb: tap for the usual amount, swipe to change
the amount, hold to pour. The bottle starts each day blurred and clears as
water is logged. The cap unscrews during a pour.

## 2. Screens and states

Every state has a light and a dark (graphite) artboard unless noted.

| State | Reference file | What differs from rest |
|---|---|---|
| Empty day (playable prototype) | `Empty-Day.dc.html` | Blur 18. Holds all gesture and timing logic. Light only. |
| Empty day, dark | `Empty-Day-Dark.dc.html` | Graphite theme. Static. |
| First launch | `First-Launch.dc.html`, `-Dark` | No day counter. Hint ring showing. |
| First glass of the day | `First-Glass.dc.html`, `-Dark` | Counter ticked up and glowing, orb glowing, "Added 250 ml" with Undo. Blur 16. |
| Partway | `Partway.dc.html`, `-Dark` | Blur 11 (750 ml). "Added 250 ml" with Undo. |
| Busy day | `Busy-Day.dc.html`, `-Dark` | Blur 0. This is the day at exactly 2 litres. |
| Beyond 2 litres (playable prototype) | `Beyond-2L.dc.html` | Starts at 1,750 ml. Bubbles on each log once sharp; a second bottle past 2 litres. Light only. |
| Swiping to adjust | `Swiping.dc.html`, `-Dark` | Orb at 1.04 scale, amount 350, "Release to set". |
| Pouring | `Pouring.dc.html`, `-Dark` | Orb at 1.06 scale, arrows hidden, amount counting up, cap off, blur 0, "Release to add". |
| Reminder prompt | `Reminder-Permission.dc.html`, `-Dark` | Day counter loops between the count and a bell. |
| Reminder notification | `Reminder-Notification.dc.html`, `-Dark` | Notification card over the scene at blur 40. |
| Cap detail | `Cap-Closed`, `Cap-Unscrewing`, `Cap-Open`, `Cap-Play` | The bottle top at 1.6×, sharp. `Cap-Play` is playable. |
| Dark alternative | `Empty-Day-Dark-B.dc.html` | Navy theme. Not chosen. Ignore unless Burak says otherwise. |

## 3. Layout

Reference frame: 390 × 844 pt. All sizes below are in that frame; treat them
as dp/pt.

| Region | Position and size |
|---|---|
| Content padding | top 56, left and right 24, bottom 26 |
| Top row | height 44, content aligned right |
| Day counter | 44 × 44 circle, top right |
| Bottom stack | centred, pinned to the bottom padding: orb, 10 gap, feedback line |
| Orb | 156 × 156 |
| Feedback line | height 20 |
| Bottle | box 220 × 500 with its top left at (85, 112); cap top at y = 112, glass base at y = 600 |
| Floor line | y = 548 |

The top row and the bottom stack are pushed apart (space between), so the
orb stays the same distance from the bottom on any height.

**Other screen sizes.** Only the 390 × 844 frame is drawn. Suggested rule:
keep the orb, counter and paddings at fixed size; centre the bottle
horizontally; scale the bottle down uniformly only when the gap between the
bottle base and the orb would drop below 16. Respect system insets: the
counter must clear the status bar or cutout, and the feedback line must
clear the home indicator. This rule is a suggestion and has not been
designed.

## 4. Design tokens

Names are proposals for bksd `design-tokens`. Alpha is written as a
percentage of white unless a colour is given.

### Colour

| Token | Light | Dark (graphite) | Used for |
|---|---|---|---|
| `color.background` | `#E6F2F5` | `#0E1113` | Screen behind the scene |
| `color.text` | `#0B2B3A` | `#F2F5F7` | Amount, counter, arrows, hint ring |
| `color.textSecondary` | `#2F5566` | `#A9B4BB` | Feedback line, notification meta |
| `color.accent` | `#0E6F94` | `#5CC8EC` | Undo, notification actions |
| `color.onAccent` | `#FFFFFF` | `#0E1113` | Text on the accent button |
| `color.glow` | `rgb(78,176,204)` | `rgb(92,200,236)` | First-glass glow |
| `counter.fill` | white 55% | white 10% | Day counter background |
| `counter.border` | white 95% | white 24% | Day counter 1 px border |
| `orb.ring` | `#FFFFFF` | white 92% | Orb outer 4 px ring |
| `orb.shadow` | `rgba(11,60,82,0.6)` | `rgba(0,0,0,0.8)` | Orb drop shadow |
| `orb.glassFill` | white 62% | white 8% | Inner circle background |
| `orb.glassBorder` | white 95% | white 28% | Inner circle 1 px border |
| `orb.waterTop` | `rgba(120,205,230,0.75)` | `rgba(40,160,205,0.6)` | Water gradient start |
| `orb.waterBottom` | `rgba(40,150,195,0.8)` | `rgba(14,110,165,0.85)` | Water gradient end |
| `orb.waterEdge` | white 90% | white 60% | 2 px line on the water surface |
| `orb.shine` | white 85% → 0 | white 30% → 0 | Highlight ellipse |
| `scene.wall` | `#EDF6F8` → `#DDEDF1` | `#171B1E` → `#0E1113` | Wall, vertical gradient |
| `scene.floor` | `#C4DEE6`, `#D6E9EE` 30%, `#E1F0F3` | `#08090A`, `#0D1012` 30%, `#121619` | Floor, vertical gradient |
| `scene.floorEdge` | white 90% | white 12% | 1 px line where wall meets floor |
| `bottle.water` | `rgba(126,208,230,0.5)`, `rgba(84,180,212,0.5)` 50%, `rgba(36,140,182,0.62)` | `rgba(84,206,240,0.62)`, `rgba(40,170,220,0.66)` 50%, `rgba(14,120,185,0.8)` | Water in the bottle |
| `cap.body` | `#0B5C7E`, `#1586B0` 28%, `#5CBFE0` 44%, `#1586B0` 62%, `#084863` | same | Cap, horizontal gradient |
| `notification.fill` | white 86% | `rgba(38,43,47,0.88)` | Notification card |

The bottle's glass (body, neck, highlights, bubbles) uses about twenty more
values. Take them from the scene block of `Empty-Day.dc.html` (light, lines
23 to 60) and `Empty-Day-Dark.dc.html` (dark, lines 20 to 57).

### Type

Family: Outfit, weights 400, 500 and 600. Bundle the font; Google Fonts lists it
under the Open Font License (check before shipping).

| Token | Size / line | Weight | Other | Used for |
|---|---|---|---|---|
| `type.amount` | 34 / 36 | 600 | letter-spacing −0.01 em | Amount in the orb |
| `type.unit` | 13 / 16 | 500 | | "ml" |
| `type.counter` | 17 | 600 | | Day counter |
| `type.feedback` | 14 / 20 | 500 | | Feedback line; Undo is 600 |
| `type.hintRing` | 11 | 600 | capitals, tracked to fill the circle | Hint ring |
| `type.notifTitle` | 18 / 24 | 600 | | "A glass of water?" |
| `type.notifMeta` | 13 / 18 | 400, app name 600 | | App name, "now" |
| `type.notifAction` | 15 | 600 | | "Add 250 ml", "Later" |
| `type.notifCount` | 20 | 600 | | Count in the notification circle |
| `type.notifRing` | 10 | 600 | capitals, tracked to fill the circle | Notification ring text |

### Motion

Easing names: `standard` = cubic-bezier(0.4, 0, 0.2, 1). `spring` stands for
a spring with a small overshoot; the prototype fakes it with
cubic-bezier(0.3, 1.3, 0.5, 1). Use a real spring in Compose.

| Token | Value |
|---|---|
| `motion.orbScale` | 220 ms, spring with overshoot (prototype: 0.3, 1.5, 0.5, 1) |
| `motion.waterLevel` | 180 ms, spring |
| `motion.blur` | 400 ms, ease-out |
| `motion.arrowsFade` | 160 ms, ease-out |
| `motion.hintFade` | 300 ms, ease-out |
| `motion.hintTurn` | one clockwise turn per 30 s, linear, endless |
| `motion.capTwist` | 420 ms, standard |
| `motion.capLift` | 360 ms, spring |
| `motion.counterSwap` | 10 s loop, 0.5 s slide, ease-in-out |
| `motion.bottleShift` | 700 ms, spring (prototype: 0.3, 1.2, 0.4, 1) |
| `motion.bubbles` | 1.3 s, ease-out |
| `motion.ripple` | 0.8 s, ease-in-out |
| `motion.notifTurn` | one clockwise turn per 18 s, linear |

## 5. Components

### Orb (the add-water control)

Reference: lines 73 to 95 of `Empty-Day.dc.html`.

| Part | Spec |
|---|---|
| Outer circle | 156 diameter. 4 px ring in `orb.ring`. Shadow: y 24, blur 40, spread −20, `orb.shadow`. |
| Band | 16 wide, between the ring and the inner circle. Transparent, so the scene shows through. Holds the hint ring. |
| Inner circle | 116 diameter. `orb.glassFill`, 1 px `orb.glassBorder`, blurs what is behind it (20 px, saturation 1.3). Clips its content. |
| Water | Fills the inner circle from the bottom. Height = min(1, shown amount ÷ 500) × 114. Vertical gradient `orb.waterTop` → `orb.waterBottom`. 2 px `orb.waterEdge` line on top. |
| Shine | Ellipse 42% × 24% of the inner circle, at left 14%, top 9%, rotated −28°. Vertical gradient `orb.shine`. |
| Amount | Centred. Number in `type.amount`, "ml" below in `type.unit`. Shows the selected amount, or the running amount while pouring. |
| Arrows | Up and down chevrons, 18 px, 2 px stroke, `color.text`. Each in a 44 × 40 touch target that starts 8 px inside the ring, at the top and at the bottom. Hidden while pouring. They are also the accessible way to change the amount. |
| Hint ring | Text on a circle of radius 62 from the centre (inside the band), reading clockwise with letter tops pointing outward. `type.hintRing`, `color.text`. Text: `TAP TO ADD · SWIPE TO ADJUST · HOLD TO POUR ·`, spaced to fill the whole circle. Turns per `motion.hintTurn`. |

Props: `selectedAmountMl`, `pourAmountMl` (when pouring), `mode` (rest,
pressed, dragging, pouring), `showHint`, `glow`.

| Mode | Scale | Other |
|---|---|---|
| rest | 1 | |
| pressed | 0.97 | |
| dragging | 1.04 | Water level and number follow the amount. |
| pouring | 1.06 | Arrows hidden. Number and water count up from 0. |

First glass of the day: the outer circle gains a 6 px halo (light: white
40%; dark: `color.glow` 18%) and a soft glow of blur 40, spread 10
(`color.glow` at 60% in light, 40% in dark). Exact shadows are in
`First-Glass.dc.html`. The artboard is a still; fade in about 200 ms, hold
about 1 s, fade out about 600 ms (suggested, not designed).

### Day counter

Reference: lines 62 to 72 of `Empty-Day.dc.html`.

- 44 circle, `counter.fill`, 1 px `counter.border`, blurs what is behind it
  (14 px, saturation 1.3). Number in `type.counter`, `color.text`.
- Hidden until the first entry ever.
- On the first entry of a day the number goes up by one and the circle glows:
  a 5 px halo (light: white 50%; dark: `color.glow` 16%) plus a soft glow of
  blur 26, spread 6 (`color.glow` at 65% in light, 45% in dark).
- It is a button. Tapping it only does something while the reminder prompt
  is showing.

**Reminder prompt (count and bell loop).** Reference:
`Reminder-Permission.dc.html`.

- The circle's content is a vertical strip of three 42 × 42 cells: count,
  bell, count. The strip slides up one cell at a time; after the third cell
  it restarts at the first, which looks identical, so the motion always goes
  the same way.
- Bell: 20 px icon, 2 px stroke, `color.text`.
- Loop of 10 s: count for about 4.5 s, slide 0.5 s, bell for about 4.5 s,
  slide 0.5 s. Keyframes: 0 to 42% at 0, 47 to 92% at −42, 97 to 100% at −84.
- Starts after the first entry ever. Tap asks for the system notification
  permission. Stops, on the count, once the user has answered.

### Feedback line

One 20-high line under the orb, centred, `type.feedback`,
`color.textSecondary`. It keeps its height when empty so the orb never
moves.

| When | Content |
|---|---|
| Rest | empty |
| Dragging | "Release to set" |
| Pouring | "Release to add" |
| After a log | "Added N ml" and an Undo text button in `color.accent`, weight 600. Undo's touch target is 44 high. Prototype shows the line for 1.8 s (see brief, open question 7). |

The playable prototype shows "Added N ml" without Undo. The stills
(`Partway.dc.html`, `First-Glass.dc.html`) show it with Undo. Build it with
Undo.

### Bottle scene

Reference: lines 23 to 60 of `Empty-Day.dc.html`. It is built from plain
shapes (rectangles, rounded rectangles, ellipses, linear and radial
gradients), so it can be drawn in code.

- Drawn on a canvas 80 px larger than the screen on every side, so the blur
  has no hard edge.
- Parts, back to front: wall, light beam (skewed −12°), floor, floor shadow,
  threaded mouth, collar, body with water, highlights and seven bubbles,
  neck, cap.
- Up to 2 litres the whole scene is blurred together. Blur radius in px:
  18 × max(0, 1 − today's total ÷ 2000), and 0 while pouring and until the
  cap is back on. Changes animate with `motion.blur`.
- The bottle's water level does not change in v1. Only the blur does.

**Past 2 litres.** Reference: `Beyond-2L.dc.html`. The room, bottle 1 and
bottle 2 are three separate layers there, each with its own blur.

| Total today | Room and bottle 1 | Bottle 2 |
|---|---|---|
| up to 2,000 ml | blurred by the rule above; bottle 1 centred at full size | not shown |
| above 2,000 ml | sharp; bottle 1 moves 84 left and scales to 0.72 | slides in to 84 right of centre at 0.72 scale; blur 18 × max(0, 1 − (total − 2000) ÷ 2000) |
| 4,000 ml and above | sharp | sharp |

- Both bottles scale from the centre of the glass base, so they stay on the
  floor. Each bottle carries its own floor shadow.
- Bottle 2 enters from 260 right of centre while fading in (400 ms). Both
  moves use `motion.bottleShift`.
- While pouring, every layer is sharp and the cap that moves is the newest
  bottle's.
- At most two bottles (brief, open question 13).

**Bubbles.** On each log, in every bottle that is sharp after that log
(bottle 1 from 2,000 ml, bottle 2 from 4,000 ml):

- Five bubbles, 5 to 10 px, start near the bottom of the water and rise 250
  px while fading in and out (`motion.bubbles`), staggered by up to 300 ms.
  They use the same fill as the seven still bubbles.
- The water's surface ellipse ripples once: its height goes to 1.7×, 0.75×,
  then back (`motion.ripple`).
- The effect is the same every time. It does not grow with the total.

### Cap

Reference: `Cap-Play.dc.html` for the look, `Empty-Day.dc.html` lines 115 to
137 for the in-app timing.

- 78 × 46, corners 12 12 5 5, gradient `cap.body`.
- Grip ridges: a repeating 9 px pattern (2 px dark `rgba(4,40,58,0.3)`, 2 px
  white 16%, 5 px clear) between 11 px from the top and 5 px from the bottom.
- Top lip: 10 px band, white 14%, 1 px dark line under it.
- Under the cap: the bottle's mouth with three thread lines (3 px, tilted
  −4°) and an elliptical opening.

| Pose | Cap transform | Ridges offset |
|---|---|---|
| closed | none | 0 |
| raised | up 12 | 72 to the right |
| off | right 62, up 66, rotated 22° | 72 |

The ridges sliding sideways under fixed shading is what reads as turning.

## 6. Gestures

All three gestures live on the orb's inner circle. Reference: lines 138 to
191 of `Empty-Day.dc.html`.

```
down            -> pressed; start a 380 ms hold timer; remember y and amount
move >= 8 px    -> dragging; cancel the hold timer
  while dragging   amount = clamp(start + round(dy / 16) * 50, 50, 500), up = more
hold timer      -> pouring (only if still down and not dragging)
  while pouring    +10 ml every 40 ms, stop at 500; open the cap
up, pouring     -> log the poured amount (0 logs nothing); close the cap
up, dragging    -> keep the new amount; log nothing
up, otherwise   -> tap: log the selected amount
cancel          -> back to rest; close the cap; log nothing
```

- A drag never turns into a pour, and a pour ignores movement.
- Arrow buttons change the amount by 50 ml, clamped to 50 to 500.

## 7. Motion

| Element | Trigger | Animation | Duration | Easing |
|---|---|---|---|---|
| Orb | mode change | scale to the mode's value | 220 ms | spring, overshoot |
| Orb water | amount change | height | 180 ms | spring |
| Arrows | pour starts / ends | fade out / in | 160 ms | ease-out |
| Hint ring | always while shown | turns clockwise | 30 s per turn | linear |
| Hint ring | first interaction | fade out, never returns | 300 ms | ease-out |
| Scene blur | any log | to the new level | 400 ms | ease-out |
| Scene blur | pour starts | to 0 | 400 ms | ease-out |
| Scene blur | cap back on | back to the day's level | 400 ms | ease-out |
| Cap | pour starts | closed → raised, ridges slide 72 | 420 ms | standard |
| Cap | 430 ms after pour starts | raised → off | 360 ms | spring |
| Cap | release | off → raised | 360 ms | spring |
| Cap | 370 ms after release | raised → closed, ridges slide back | 420 ms | standard |
| Bubbles | a log, in each sharp bottle | five bubbles rise 250 and fade | 1.3 s, up to 300 ms stagger | ease-out |
| Water surface | a log, in each sharp bottle | one ripple | 0.8 s | ease-in-out |
| Bottle 1 | total passes 2,000 ml | moves 84 left, scales to 0.72 | 700 ms | spring |
| Bottle 2 | total passes 2,000 ml | slides in from the right, fades in over 400 ms | 700 ms | spring |
| Day counter | reminder prompt | count ↔ bell, slide up | 10 s loop | ease-in-out |
| Day counter, orb | first glass of the day | glow | suggested 200 in, 1 s hold, 600 out | ease |
| Notification ring | while shown | turns clockwise | 18 s per turn | linear |

Cap edge cases:
- Released while the cap is still twisting open (pose raised): go straight
  to closed in 420 ms. The scene stays sharp for 430 ms after release.
- Released with the cap off: the scene stays sharp for 800 ms after release,
  then the blur returns.

The cap boards (`Cap-Play`) use slower timings (700 and 520 ms) to show the
motion off. The app uses the faster ones above.

**Haptics** (from the design brief; not in the prototype):

| Moment | Haptic |
|---|---|
| Each 50 ml step while swiping | light tick |
| A log by tap | firm tap |
| While pouring | soft continuous hum |
| First glass of the day | soft pattern |

**Reduced motion.** The prototype stops the hint ring, the counter loop and
the notification ring. Suggested for the app: also replace the cap motion
and the blur fades with short cross-fades, and swap count and bell with a
cross-fade so the reminder prompt is still visible.

## 8. Reminder notification

Reference: `Reminder-Notification.dc.html`, `-Dark`.

| Part | Spec |
|---|---|
| Card | 12 from the left and right edges, 72 from the top. Padding 16 18 16 14. Corner radius 30. `notification.fill`. Row, 12 gap, centred vertically. |
| Count block | 88 × 88. A 52 circle in the middle (accent at 8% fill, 1.5 px accent border at 40%; dark: 12% and 45%) with the days-logged count in `type.notifCount`. |
| Ring text | Around the circle, radius 33. `type.notifRing`, `color.text`. Text: `TIME FOR A GLASS OF WATER ·`. Turns per `motion.notifTurn`. |
| Meta | App name and "now", `type.notifMeta`, `color.textSecondary`. |
| Title | "A glass of water?", `type.notifTitle`. |
| Actions | "Add N ml": 44 high, padding 0 18, radius 22, `color.accent` fill, `color.onAccent` text. "Later": 44 high, text button in `color.accent`. Both `type.notifAction`. 4 gap. |

The count shown is the days logged so far (today not yet logged).

Platform reality, as far as I know (verify before planning this change):
- The collapsed notification is drawn by the system: app icon, title, body,
  action buttons. The designed card can only be the expanded view.
- iOS needs a separate Notification Content Extension target for a custom
  expanded view. It cannot be Compose.
- Android can use a custom layout, but treat it as static: no turning text.
- So the safe v1 is a standard notification with the title "A glass of
  water?" and the two actions. The custom card is brief open question 5.

## 9. Edge cases

- **No entries ever.** No day counter, hint ring showing, blur 18.
- **New day.** Blur returns to 18. The counter keeps its number until the
  first entry of the day.
- **Exactly 2 litres.** One sharp bottle. The log that reached it plays the
  bubbles.
- **More than 2 litres.** A second bottle appears and clears over the next
  2 litres. Bubbles play in bottle 1 on every log.
- **More than 4 litres.** Both bottles are sharp. Each log plays the bubbles
  in both. No third bottle.
- **Undo across 2 litres.** If Undo takes the total back to 2,000 ml or
  less, bottle 2 leaves the way it came and bottle 1 returns to the centre.
- **Pour released at 0 ml.** Nothing is logged and no feedback line shows.
  The cap still closes.
- **Pour reaches 500 ml.** The count stops at 500 and waits for release.
- **Undo.** Removes the last entry. If that was the day's only entry, the
  counter goes back down and the blur returns to its earlier level.
- **Large counts.** The counter is 44 wide; three digits fit at 17 px. For
  four digits, shrink the type rather than the circle (not designed).
- **Longer languages.** The hint ring is spaced to fill the circle; a longer
  translation needs a smaller size or shorter wording. The feedback line is
  one line; do not let it wrap.
- **Permission denied.** The count-and-bell loop stops. Do not ask again.
- **Notification "Add" action.** Logs the usual amount without opening the
  app. The next launch shows the updated blur and counter.

## 10. Accessibility

- **Orb.** One button. Label: "Add N ml". Activating it logs the selected
  amount. Expose increase and decrease as accessibility actions (or the
  arrow buttons): "Increase by 50 ml", "Decrease by 50 ml".
- **Pour** has no screen-reader equivalent. Changing the amount and tapping
  covers it.
- **Day counter.** Label: "N days logged". While the reminder prompt shows:
  "N days logged. Turn on a daily reminder".
- **Feedback line.** Announce "Added N ml" politely. Undo is a button.
- **Hint ring, bottle, cap.** Decorative. Hide from screen readers.
- **Focus order.** Day counter, orb, increase, decrease, Undo when present.
- **Touch targets.** 44 minimum everywhere. The arrows are 44 × 40 in the
  design; make them 44 × 44.
- **Contrast.** Text and icon colours were picked to reach 4.5:1 on the
  glass and on the water in both themes, by estimate only. Measure them on
  device. The hint ring sits on the blurred scene: check it over the darkest
  part of the floor shadow.
- **Large text.** The amount and the counter live in fixed circles. Cap
  their scaling so they do not clip, and let the feedback line grow.

## 11. Implementation notes for Compose Multiplatform

Untested advice. Verify each point when its change is planned.

- **Scene blur.** `Modifier.blur` needs Android 12 (API 31). Below that it
  does nothing. Fallback for API 26 to 30: render the scene once blurred and
  once sharp and cross-fade between them by the blur fraction.
- **Frosted glass** on the orb and the counter: the Haze library does
  backdrop blur on Android and iOS. Fallback: the same fills at a higher
  alpha with no blur.
- **Text on a circle.** As far as I know there is no shared
  `drawTextOnPath`. Measure each character with `TextMeasurer` and draw it
  rotated around the centre, adding equal extra spacing so the text closes
  the circle. Rotate the whole layer for the turn.
- **Gestures.** One `pointerInput` with `awaitEachGesture` implementing the
  rules in section 6. Do not stack click, long-click and drag modifiers.
- **Springs.** Replace the cubic-bezier stand-ins with `spring()` and tune
  on device.
- **Bottle.** Draw it on a `Canvas`. Keep the cap as its own layer so it can
  move above everything.
- **Haptics and reduced motion** need `expect`/`actual`: the hum while
  pouring and the reduce-motion setting are platform APIs.
- **Notifications** are local and scheduled on the device. One a day is far
  below the system limits.

## 12. Not designed yet

Ask before building any of these:

- Screen sizes other than 390 × 844, tablets, landscape.
- The first-glass glow's timing.
- How the feedback line appears and leaves.
- An error state if saving an entry fails.
- The app icon, the store screenshots and the splash colour.
- Dark versions of the four cap detail boards (the cap is the same in dark;
  only the glass around it changes).
- A dark version of the two-bottle state. Use the dark bottle from
  `Empty-Day-Dark.dc.html` with the same positions and timings.
- Undo across 2 litres (the rule in section 9 is a suggestion; the prototype
  has no Undo).
