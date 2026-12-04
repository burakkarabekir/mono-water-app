# Decisions: add-logging

Confirmed with Burak on 2026-12-03.

## Summary

The orb starts working. A tap logs the usual amount, a vertical swipe or the arrows change it, and press-and-hold pours an amount that is logged on release. Entries are saved on the phone with their local day; the usual amount and "hint seen" are remembered. After a log, "Added N ml" with Undo shows for 4 seconds. The hint ring now comes and goes while the screen is idle instead of staying on. Blur, the day counter, the cap and haptics stay untouched: they belong to changes 3 and 4.

## Decisions

### D1 - Units
- **Question**: Which units does the app show at launch (brief open question 3)?
- **Decision**: ml and oz are both wanted for v1, and the oz designs will be added later. This change ships ml only, stores every amount in ml, and keeps formatting in one place so a unit can be added.
- **Alternatives**: ml only for v1 (recommended); ml and oz by locale now.
- **Why**: Burak: "ml and oz, designs will be added later".
- **Depends on**: -

### D2 - Day boundary
- **Question**: When does a new day start (brief open question 6)?
- **Decision**: Local midnight. An entry keeps the day it was logged on, even if the time zone changes afterwards.
- **Alternatives**: 04:00 local time.
- **Why**: Matches what people call today.
- **Depends on**: -

### D3 - How long Undo stays
- **Question**: How long does "Added N ml · Undo" stay (brief open question 7)?
- **Decision**: 4 seconds. A new log replaces it and restarts the time.
- **Alternatives**: 1.8 seconds (prototype); until the next touch.
- **Why**: 1.8 seconds is short for reaching Undo.
- **Depends on**: -

### D4 - Screen state
- **Question**: How are the screen's state and gesture logic held?
- **Decision**: bksd `:state`, with AppState's Transform through `screenState(...)`, as the brief says.
- **Alternatives**: A plain state holder class in the app (recommended).
- **Why**: Not stated; it proves that SDK in a real app.
- **Depends on**: -

### D5 - Dates
- **Question**: How does the app work out an entry's local day?
- **Decision**: kotlinx-datetime, added to bksd's version catalog and used by the app.
- **Alternatives**: Platform code (java.time and Foundation) behind expect/actual.
- **Why**: Later changes need dates too.
- **Depends on**: D2

### D6 - Feedback line motion
- **Question**: How does the feedback line appear and leave (not designed)?
- **Decision**: It fades in over about 200 ms and out over about 300 ms; text changes cross-fade. With reduced motion it switches instantly.
- **Alternatives**: Instant, as the prototype.
- **Why**: -
- **Depends on**: -

### D7 - Save failure
- **Question**: What is shown if saving an entry fails (not designed)?
- **Decision**: "Couldn't save. Try again." in the feedback line in place of "Added N ml", without Undo. Nothing counts as logged.
- **Alternatives**: Show nothing.
- **Why**: The person must not believe a lost entry was saved.
- **Depends on**: -

### D8 - Turkish texts
- **Question**: Are the proposed Turkish texts right?
- **Decision**: Yes: "Ayarlamak için bırak", "Eklemek için bırak", "%d ml eklendi", "Geri al", "Kaydedilemedi. Tekrar dene."
- **Alternatives**: Burak's own wording.
- **Why**: -
- **Depends on**: -

### D9 - When the hint ring is visible
- **Question**: Burak, during planning: "the text around the orb button should be visible and invisible with animation, no need to drawn the text every time, it's an information text". When is the ring visible?
- **Decision**: It comes and goes while the screen is idle: it fades in, stays a few seconds, fades out, and returns about every 20 seconds, until the first interaction ever. After that it never shows. First guesses to tune: visible 6 s, hidden 14 s, fades of 300 ms. This replaces the brief's "shown constantly until the first interaction".
- **Alternatives**: Briefly at each launch (recommended); briefly on every launch forever.
- **Why**: It is information, not decoration; it should not be on screen all the time.
- **Depends on**: -

### D10 - Hint ring turning
- **Question**: Does the ring still turn while visible?
- **Decision**: Yes, one turn per 30 seconds as designed. It is not composed while hidden.
- **Alternatives**: Stand still.
- **Why**: -
- **Depends on**: D9

### Confirmed from the brief and the prototype (not asked again)

- Default 250 ml, steps of 50, range 50 to 500; the selected amount is remembered between launches.
- Tap logs the selected amount. A vertical move of 8 or more starts a drag: 50 ml per 16 of travel, up is more; releasing keeps the amount and logs nothing.
- Holding 380 ms without moving starts a pour: 10 ml every 40 ms from 0, stopping at 500, logged on release; releasing at 0 logs nothing. A drag never becomes a pour and a pour ignores movement. A cancelled touch logs nothing.
- The arrows change the amount by 50 ml.
- The hint ring leaves for good after the first tap log, drag, or arrow press (D9 covers when it shows before that).
- Undo removes the entry it was shown for.
- Entries carry amount, time and source.

## Facts

- `screenState(initialValue, scope, dispatcherProvider, container, produce: @Composable (R) -> R): State<R>` forwards to AppState 1.0.0-alpha03's `transform`; `produce` is a composable run off the main thread, so it can hold `remember`ed state and `LaunchedEffect` timers - source: `../bksd/state/src/commonMain/kotlin/com/bksd/state/ScreenState.kt`
- bksd's own sample uses plain Compose state, not `screenState`, for its screens, so this app is its first real use - source: `../bksd/sample/composeApp/src/commonMain/kotlin/com/bksd/sample/composeapp/ProductDetailRoot.kt`
- `roomDatabaseBuilder(path, factory, dispatcherProvider)` with Android `(context, name, …)` and iOS `databasePath(name)`; the `com.bksd.convention.room` plugin adds KSP, Room 3.0.3 and schema export to `schemas/` - source: `../bksd/store/db/`, `../bksd/build-logic/convention/src/main/kotlin/RoomConventionPlugin.kt`
- Room-backed tests cannot run on the Android host JVM (no native SQLite there) and are `*DeviceTest` classes run on the iOS simulator - source: `../bksd/AGENTS.md`, `:store:db` note
- `preferencesStore(...)` gives a DataStore of preferences per file - source: `../bksd/store/prefs/src/commonMain/kotlin/com/bksd/store/prefs/PreferencesStore.kt`
- bksd's catalog has no date library - source: `grep datetime ../bksd/gradle/libs.versions.toml`
- The prototype sets "used" (which hides the hint) on a tap log, on drag release and on an arrow press, but not on a pour released at 0 - source: `docs/monowater-design/reference/Empty-Day.dc.html`, lines 109 to 191
- The stills show "Added 250 ml" with Undo; the playable prototype shows it without - source: `docs/monowater-design-handoff.md`, Feedback line
- Orb scale per mode: rest 1, pressed 0.97, dragging 1.04, pouring 1.06, over 220 ms with overshoot; water height over 180 ms; arrows fade over 160 ms; hint fades over 300 ms - source: `docs/monowater-design-handoff.md`, sections 5 and 7

## Out of scope

- Ounces on screen (D1) until their designs exist.
- Scene blur changes, the day counter, the first-glass glow, bubbles, the second bottle (change 3).
- Cap motion, the sharp scene while pouring, haptics (change 4).
- Reminders and the notification's "Add" action (change 5).
- Screen-reader actions for increase and decrease, large text (change 6). The orb and the arrows are plain buttons to accessibility services in this change.
- Editing or listing past entries.

## Deferred

- Ounce designs: step size, range, orb text, and which locales get ounces - settle before: the change that adds ounces
- The kotlinx-datetime version (current stable, read at apply time) - settle before: implementation
- Brief open questions 2 and 13 - settle before: change 3, day and blur
- Brief open questions 5, 8 and 9 - settle before: change 5, reminders
- Brief open question 11 - settle before: change 7, release
