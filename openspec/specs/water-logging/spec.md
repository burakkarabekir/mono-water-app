# water-logging Specification

## Purpose

Defines how a person records water in the app: choosing the usual amount, logging by tap or by pouring, undoing a log, and what the app saves and remembers between launches.

## Requirements

### Requirement: Usual amount
The app SHALL keep one selected amount in ml, 250 at first use, changeable in steps of 50 between 50 and 500, and SHALL remember it between launches.

#### Scenario: First use
- **WHEN** the app is opened for the first time
- **THEN** the selected amount is 250 ml

#### Scenario: Remembered amount
- **WHEN** the amount is changed to 350 ml and the app is closed and opened again
- **THEN** the selected amount is 350 ml

### Requirement: Changing the amount by swipe
A vertical move of 8 or more on the orb SHALL start a drag that changes the selected amount by 50 ml for every 16 of travel, upward for more, within 50 to 500, or down to the Reset stop one step below 50 when today has entries. Releasing SHALL keep the new amount and log nothing.

#### Scenario: Swipe up
- **WHEN** the orb is dragged up by 32 from 250 ml and released
- **THEN** the selected amount is 350 ml and no entry is saved

#### Scenario: Limits
- **WHEN** the orb is dragged down far past the lower limit
- **THEN** the selected amount stops at 50 ml

#### Scenario: Small movement
- **WHEN** a touch moves by less than 8 and is released before the hold time
- **THEN** it counts as a tap

#### Scenario: Down to the Reset stop
- **WHEN** today has entries and the orb is dragged down past 50 ml
- **THEN** the orb stops at Reset and no entry is saved or removed

### Requirement: Changing the amount by arrows
The up arrow SHALL raise and the down arrow SHALL lower the selected amount by 50 ml within 50 to 500, logging nothing. When today has entries the down arrow SHALL go one step below 50 to the Reset stop.

#### Scenario: Up arrow
- **WHEN** the up arrow is tapped at 250 ml
- **THEN** the selected amount is 300 ml and no entry is saved

#### Scenario: Arrow at the limit
- **WHEN** the up arrow is tapped at 500 ml
- **THEN** the selected amount stays 500 ml

#### Scenario: Down arrow to Reset
- **WHEN** today has entries and the down arrow is tapped at 50 ml
- **THEN** the orb is at the Reset stop

### Requirement: Logging by tap
A tap on the orb SHALL save one entry with the selected amount.

#### Scenario: Tap
- **WHEN** the orb is tapped at 250 ml
- **THEN** an entry of 250 ml is saved

#### Scenario: Two taps
- **WHEN** the orb is tapped twice
- **THEN** two entries are saved

### Requirement: Logging by pour
Holding the orb for 380 ms without moving SHALL start a pour that counts up from 0 by 10 ml every 40 ms and stops at 500. Releasing SHALL save one entry with the poured amount, or nothing when it is 0. A pour SHALL ignore movement, and a drag SHALL never become a pour.

#### Scenario: Pour and release
- **WHEN** the orb is held until the pour shows 200 ml and released
- **THEN** an entry of 200 ml is saved and the selected amount is unchanged

#### Scenario: Pour to the limit
- **WHEN** the orb is held long after the pour reaches 500 ml
- **THEN** the pour stays at 500 ml until release

#### Scenario: Released at once
- **WHEN** the orb is released as the pour starts, at 0 ml
- **THEN** no entry is saved

#### Scenario: Moving while pouring
- **WHEN** the finger moves up during a pour
- **THEN** the pour continues and the selected amount does not change

### Requirement: Cancelled touch
A touch the system cancels SHALL log nothing and return the orb to rest.

#### Scenario: Cancel during a pour
- **WHEN** a pour is interrupted by the system
- **THEN** no entry is saved

### Requirement: Saved entry
Each entry SHALL record its amount in ml, the time it was logged, the local calendar day at that time with days starting at local midnight, and whether it came from a tap or a pour. Entries SHALL stay on the device and survive closing the app.

#### Scenario: Entry survives a restart
- **WHEN** an entry is saved and the app is closed and opened again
- **THEN** the entry is still stored

#### Scenario: Just after midnight
- **WHEN** an entry is logged at 00:30 local time
- **THEN** its day is the new calendar day

#### Scenario: Time zone changes later
- **WHEN** the device's time zone changes after an entry was logged
- **THEN** the entry keeps the day it was logged on

### Requirement: Undo
After a log the app SHALL offer Undo for 4 seconds, and using it SHALL remove exactly the entry it was offered for.

#### Scenario: Undo in time
- **WHEN** Undo is used within 4 seconds of a 250 ml log
- **THEN** that entry is removed

#### Scenario: Undo after two logs
- **WHEN** two entries are logged in a row and Undo is used
- **THEN** only the second entry is removed

#### Scenario: Time runs out
- **WHEN** 4 seconds pass after a log
- **THEN** Undo is no longer offered and the entry stays

### Requirement: Save failure
When an entry cannot be saved, the app SHALL say so, SHALL NOT offer Undo, and SHALL NOT treat the amount as logged.

#### Scenario: Saving fails
- **WHEN** a tap cannot be saved
- **THEN** the feedback line reads "Couldn't save. Try again." and no entry exists

### Requirement: Amounts in ml
The app SHALL show amounts in ml and SHALL store every amount in ml.

#### Scenario: Shown unit
- **WHEN** the orb shows the selected amount
- **THEN** the unit under the number is "ml"

### Requirement: Reset stop
When today has at least one entry, the amount SHALL have one more stop below 50 ml, called Reset, where the orb shows "Reset today" in place of an amount. With no entries today the stop SHALL NOT exist. The Reset stop SHALL NOT be remembered as the usual amount.

#### Scenario: Shown at the stop
- **WHEN** the orb is at the Reset stop
- **THEN** it shows a reset icon with "Reset today", no amount and no water, and the line under it reads "Tap to reset today"

#### Scenario: Nothing logged today
- **WHEN** today has no entries and the orb is dragged down
- **THEN** it stops at 50 ml

#### Scenario: Dragging at the stop
- **WHEN** the orb is being dragged and is at the Reset stop
- **THEN** the line reads "Release, then tap to reset"

#### Scenario: Reopening the app
- **WHEN** the app is closed at the Reset stop and opened again
- **THEN** the orb shows the usual amount

### Requirement: Resetting today
A tap on the orb at the Reset stop SHALL remove every entry of today, return the orb to the usual amount, and offer Undo for 4 seconds; Undo SHALL restore exactly the removed entries with their original times. Entries of other days SHALL NOT be touched.

#### Scenario: Reset
- **WHEN** today has three entries and the orb is tapped at the Reset stop
- **THEN** today has no entries, the line reads "Today reset" with Undo, and the orb shows the usual amount

#### Scenario: Undo
- **WHEN** Undo is used within 4 seconds of a reset
- **THEN** today's three entries are back with their original times

#### Scenario: Other days
- **WHEN** today is reset
- **THEN** yesterday's entries are unchanged

#### Scenario: Pouring at the stop
- **WHEN** the orb is held at the Reset stop
- **THEN** a pour starts and logs as usual, and nothing is reset
