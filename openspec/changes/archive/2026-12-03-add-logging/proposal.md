# Proposal

## Why

The screen is drawn but does nothing. Logging is the app's whole purpose, and every later change (day counter, blur, cap, reminders) reads the entries this one starts saving. It is step 2 of the brief's suggested order and settles the brief's open questions 3, 6 and 7.

## What Changes

- The orb reacts: tap logs the usual amount, a vertical swipe or the arrows change it, press-and-hold pours and logs on release.
- The orb scales with its mode, its water follows the amount, and the arrows hide while pouring.
- Entries (amount in ml, time, local day, source) are saved in a database on the phone.
- The usual amount and "hint seen" are remembered between launches.
- The feedback line shows "Release to set", "Release to add", "Added N ml" with Undo for 4 seconds, or a save-failure message, fading in and out.
- Undo removes the entry it was shown for.
- The hint ring comes and goes while the screen is idle (fades in, stays a few seconds, fades out, returns about every 20 seconds) and leaves for good at the first interaction. This replaces the constant ring of the app shell.
- Screen state is produced with bksd `:state` (AppState Transform).
- New dependencies: bksd `:foundation`, `:state`, `:store:db`, `:store:prefs`; Room through bksd's `room` convention; kotlinx-datetime, added to bksd's catalog in a small bksd change first.
- New English and Turkish strings.

## Capabilities

### New Capabilities

- `water-logging`: choosing an amount, logging by tap and by pour, what is saved, Undo, and what is remembered between launches.

### Modified Capabilities

- `water-screen`: the Orb requirement loses "nothing changes" and gains its modes; the Hint ring requirement changes to coming and going while idle and leaving for good at first interaction; the Feedback line requirement gains its contents and motion.

## Impact

- `composeApp`: new `data/` (database, entries, preferences), `water/` state production and gesture handling; `Orb`, `OrbArrow`, `HintRing`, `FeedbackLine`, `WaterScreen`, `WaterRoot`, `App` and both platform entry points change; `schemas/` appears.
- `settings.gradle.kts`: four more substitution lines. `composeApp/build.gradle.kts`: `room` and `serialization` conventions if needed, new dependencies.
- bksd: one catalog entry for kotlinx-datetime, as its own small bksd change.
- Screenshot baselines of the first-launch state must stay unchanged (the ring is visible at launch).
