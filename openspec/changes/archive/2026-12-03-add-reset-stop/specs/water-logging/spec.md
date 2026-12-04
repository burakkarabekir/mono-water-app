# Spec Delta

## ADDED Requirements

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

## MODIFIED Requirements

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
