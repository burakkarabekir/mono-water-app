# Spec Delta

## MODIFIED Requirements

### Requirement: Orb
The orb SHALL show a white ring, a frosted inner circle with water whose height follows the shown amount (full at 500 ml), the shown amount with "ml" under it, an up arrow at the top and a down arrow at the bottom. The shown amount SHALL be the selected amount, or the running amount while pouring. The orb SHALL scale to 0.97 while pressed, 1.04 while dragging and 1.06 while pouring, and SHALL hide its arrows while pouring.

#### Scenario: Orb at rest
- **WHEN** the screen is shown with 250 ml selected
- **THEN** the orb shows 250 ml with the water at half height and both arrows visible

#### Scenario: Touching the orb
- **WHEN** the orb is touched and not yet moved or held long enough to pour
- **THEN** the orb is slightly smaller than at rest

#### Scenario: Dragging
- **WHEN** the amount is dragged to 350 ml
- **THEN** the orb is larger than at rest and its number and water show 350 ml

#### Scenario: Pouring
- **WHEN** a pour is running
- **THEN** the orb is at its largest, the arrows are hidden and the number counts up from 0

#### Scenario: Back to rest
- **WHEN** the touch ends
- **THEN** the orb returns to its rest size and shows the selected amount with both arrows

### Requirement: Hint ring
The hint ring SHALL show its text on a circle inside the orb's band, spaced to close the circle exactly, turning clockwise once every 30 seconds while visible. Until the first interaction ever it SHALL come and go while the screen is idle: fade in at launch, stay about 6 seconds, fade out, and return about every 20 seconds. It SHALL be hidden while dragging or pouring, and SHALL leave for good at the first tap log, drag or arrow press, on this and every later launch.

#### Scenario: Ring closes
- **WHEN** the hint ring is shown in English or in Turkish
- **THEN** the text fills the whole circle with even spacing and no gap or overlap where it ends

#### Scenario: Reduced motion
- **WHEN** the system's reduce-motion setting is on
- **THEN** the hint ring appears and disappears without fading and does not turn

#### Scenario: At launch
- **WHEN** the app is opened with nothing ever logged
- **THEN** the hint ring fades in

#### Scenario: Idle screen
- **WHEN** the screen is left untouched for a minute before any interaction
- **THEN** the hint ring has faded out and come back more than once

#### Scenario: First interaction
- **WHEN** the orb is tapped for the first time ever
- **THEN** the hint ring fades out and does not come back

#### Scenario: Later launch
- **WHEN** the app is opened after the hint ring has left for good
- **THEN** no hint ring is shown

#### Scenario: Pour released at nothing
- **WHEN** the very first touch is a pour released at 0 ml
- **THEN** the hint ring keeps coming and going afterwards

### Requirement: Feedback line
The feedback line SHALL keep its height of 20 under the orb when it has no text. It SHALL read "Release to set" while dragging, "Release to add" while pouring, and after a log "Added N ml" with an Undo button for 4 seconds, on one line. Its content SHALL fade in and out, or switch instantly with reduced motion.

#### Scenario: Empty line
- **WHEN** the feedback line is empty
- **THEN** the orb sits at the same position as when the line has text

#### Scenario: Dragging
- **WHEN** the amount is being dragged
- **THEN** the line reads "Release to set"

#### Scenario: Pouring
- **WHEN** a pour is running
- **THEN** the line reads "Release to add"

#### Scenario: After a log
- **WHEN** 250 ml is logged
- **THEN** the line reads "Added 250 ml" with Undo, and is empty again after 4 seconds

#### Scenario: After Undo
- **WHEN** Undo is used
- **THEN** the line is empty

#### Scenario: Turkish
- **WHEN** the device language is Turkish and 250 ml is logged
- **THEN** the line reads "250 ml eklendi" with "Geri al"
