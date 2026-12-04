# Water app v1: brief (as designed)

Replaces the earlier brief. The design was finished on 2026-12-02 and this
brief follows it. It is input for the careful-planning interview, not
`decisions.md`: the interview confirms, changes or rejects each point and
writes the decisions itself.

- Design spec: `docs/monowater-design-handoff.md`
- Reference screens (HTML sources of every artboard): `docs/monowater-design/reference/`
- Canvas (view and play the prototype): https://claude.ai/artifact/PoG54756r3dLZdjtZX9Fmp

## Why this app

- It is the first real store release on bksd. Its job is to prove the SDKs,
  the build-logic and the release pipeline on Android and iOS.
- It is not expected to be the business. Water trackers are a crowded
  category, so the bet is feel: one calm screen, one satisfying gesture,
  Apple-quality motion on both platforms.

## Decided with Burak (2026-12-02)

- One screen. No splash, no onboarding, no sign-in, no paywall, no settings
  screen, no history or charts.
- Free. No ads, no billing, no tip jar, no account, no backend. Data stays on
  the phone.
- No daily goal. A day counts when any amount is logged.
- The add-water control is the first thing on screen and works by gesture:
  tap adds the usual amount, swipe up or down changes it, press and hold
  pours.
- The background is a bottle that starts the day blurred and clears a little
  with every glass. It goes fully sharp while pouring.
- Past 2 litres: every log sends bubbles up through the sharp bottle, and the
  first log past 2 litres brings in a second bottle that starts blurred.
- The bottle cap unscrews when a pour starts and screws back on at release.
- A small day counter sits top right. It counts days logged and never shames
  a missed day.
- Reminders aim at consistency, not pressure: at most one a day, fewer when
  they are ignored.
- The reminder permission is asked on the day counter itself (the count
  swaps with a bell), never with a sheet and never at launch.
- No AI model. "Learning" is pattern maths on the phone.
- Android and iOS, Compose Multiplatform, built on bksd. Same design on both.
- Unlockable features for regular users are a later idea, not v1.

## Behaviour rules

These come from the playable prototypes (`Empty-Day.dc.html`, and
`Beyond-2L.dc.html` for the rules past 2 litres). Numbers marked
"tune" are first guesses that have not been tested on a phone.

**Amount**
- Default 250 ml. Steps of 50 ml. Range 50 to 500 ml.
- The selected amount is remembered between launches (the "usual glass").

**Logging**
- Tap: log the selected amount.
- Swipe up or down on the control: change the selected amount, 50 ml per
  16 px of travel (tune). Nothing is logged.
- Press and hold 380 ms (tune) without moving: pour. The amount counts up
  from 0 at 250 ml per second, stops at 500 ml, and is logged on release.
  Releasing at 0 logs nothing.
- After a log, "Added N ml" with Undo shows under the control, then fades.
  Undo removes that entry.

**Day counter**
- Shows the number of distinct local days with at least one entry. It never
  resets.
- Hidden until the first entry ever. Ticks up, with a glow, on the first
  entry of a day.

**Blur**
- Blur level = 18 × max(0, 1 − today's total ÷ 2000 ml). So the bottle is
  fully sharp at 2 litres. This 2-litre reference is an invisible constant,
  not a goal shown to the user (open question 2).
- While pouring, and until the cap is back on, blur is 0.

**Past 2 litres** (from the second prototype, `Beyond-2L.dc.html`)
- Bubbles: when a bottle is fully sharp, each log sends a few bubbles up
  through its water and ripples its surface. The effect is the same size
  every time; it does not grow with the total.
- Second bottle: the first log that takes the day past 2,000 ml slides the
  first bottle left, smaller, and brings a second bottle in beside it. The
  second starts blurred and clears over the next 2 litres:
  18 × max(0, 1 − (total − 2000) ÷ 2000).
- During a pour the cap that unscrews is the newest bottle's.
- At most two bottles. Past 4 litres only the bubbles respond (open
  question 13).
- A new day starts again with one blurred bottle.

**Hint**
- "TAP TO ADD · SWIPE TO ADJUST · HOLD TO POUR ·" turns slowly in the band
  around the control until the first interaction ever, then never returns.

**Reminder prompt**
- After the first entry ever, the day counter loops between the count and a
  bell. Tapping it asks for the system notification permission. The loop
  stops after the answer, whatever it is.

**Reminders** (agreed in conversation, not in the prototype)
- At most one notification a day, around the time the user usually logs
  their first glass.
- Skipped if the user has already logged that day.
- If reminders are ignored several days running, send them less often
  (every few days), and never more.
- Short friendly lines that vary, for example "A glass of water?".
- Actions on the notification: "Add N ml" (the usual amount), which logs
  without opening the app, and "Later".

## Not in v1

Daily goal, today's total as a number, history, charts, onboarding, settings
screen, accounts, sync, ads, subscriptions, tip jar, home-screen widget,
watch app, other drinks, units other than ml (open question 3), unlockable
features, any AI model, any network call.

## How it uses bksd

| Need | bksd module |
|---|---|
| Entries (amount, time, source) and the queries behind the counter, blur and reminder timing | store-db (Room) |
| Selected amount, hint seen, reminder prompt state | store-prefs (DataStore) |
| Screen state | state (AppState) |
| Colors, type, motion values, light and dark | design-tokens |
| Orb, day counter, bottle scene | components (only if generic enough), otherwise the app |
| Single root, deep link from a notification tap | navigation |
| Not needed in v1 | network, paging, paging-ui, store-secure, navigation-ui tabs |

bksd rule: a feature enters an SDK only when this app needs it. Gesture
handling, haptics, notifications and the bottle drawing stay in the app
unless a second app needs them.

## Known technical risks

Each needs a look before or during its change. Details are in the handoff.

1. **Blur below Android 12.** Compose blur needs API 31. bksd's minSdk is 26,
   so older phones need a fallback.
2. **Text on a circle.** The hint ring needs glyphs laid out along a circle in
   shared code.
3. **Frosted glass.** The control and the counter blur what is behind them.
   This needs a library or a plain translucent fallback.
4. **Three gestures on one control.** Tap, vertical drag and hold must be one
   state machine, not three stacked modifiers.
5. **Haptics.** Step ticks, a firm tap on add and a soft hum while pouring
   need platform code on each side.
6. **Custom notification card.** The designed card with the day counter and
   looping text cannot be the collapsed system notification. See open
   question 5.

## Open questions for the interview

1. App name, bundle and application ID (under `com.bksd`?), and where the
   app lives: a module inside the bksd repo for now, or its own repo.
2. Blur reference: fixed 2 litres, or the user's own usual daily amount once
   there is a week of data.
3. Units: ml only at launch, or ml and oz by locale.
4. Languages at launch: English only, or English and Turkish.
5. Notification: ship a standard system notification with the two actions
   in v1 and treat the custom card as a later change, or build the custom
   expanded card now (an extra iOS extension target).
6. Day boundary: local midnight, or a later cut-off such as 04:00.
7. How long "Added N ml · Undo" stays (prototype: 1.8 s, which is short for
   an undo).
8. Reminder prompt: how long the count-and-bell loop keeps showing if it is
   never tapped.
9. Reminder back-off numbers: how many ignored days before slowing down, and
   how far.
10. Dark theme: graphite is drawn for every screen; navy exists only as one
    alternative screen. Confirm graphite.
11. Crash reporting: is a crash reporter acceptable with "nothing leaves the
    phone"? It affects the privacy labels.
12. Minimum OS versions (bksd default is Android minSdk 26).
13. Bottles past 4 litres: the prototype stops at two bottles so the app
    does not reward very high intake. Confirm, or allow a third.

## Suggested order of OpenSpec changes

Each is a separate `/openspec-propose` run, small enough to review.

1. **App shell.** Module, tokens for light and dark, the Outfit font, and
   the static screen: bottle scene, control and counter with no behaviour.
2. **Logging.** The gesture state machine, entries in store-db, the usual
   amount, the feedback line with Undo, the hint ring.
3. **Day and blur.** Day counter, first-glass moment, blur level and its
   fades, then bubbles and the second bottle past 2 litres.
4. **Pour and cap.** Pour visuals, cap unscrew and screw, haptics.
5. **Reminders.** Permission prompt on the counter, scheduling rules, the
   notification and its actions.
6. **Accessibility and polish.** Screen readers, large text, reduced motion,
   old-Android fallbacks.
7. **Release.** Signing, store listings, privacy labels, CI builds for both
   stores.

## Done for v1

- Live on Google Play and the App Store.
- From a cold start, a glass is logged with one tap, with nothing shown
  before the control.
- Crash-free sessions above 99.5%.
- The screen matches the reference artboards in light and dark on a current
  iPhone and a current Android phone.

## Kickoff prompt for Claude Code

```
Read docs/monowater-v1-brief.md and docs/monowater-design-handoff.md. The
HTML sources of every designed screen are in
docs/monowater-design/reference/ (start with Empty-Day.dc.html, which is the
playable prototype and holds the exact gesture and timing logic).

We are starting the first app on bksd. Run /openspec-propose for change 1 in
the brief's "Suggested order" (the app shell). Use the brief as input to the
careful-planning interview: confirm the "Decided" points quickly and spend
the interview on the open questions change 1 depends on (1, 4, 10 and 12).
Leave the others under Deferred with the change each must be settled before.
Do not invent behaviour the brief and the handoff do not cover: ask.
```
