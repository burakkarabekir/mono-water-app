# total-scale Specification

## Purpose

Defines the measuring scale on the bottle: when it appears, what it shows up to and past two litres, and how the bottle is held or activated to show today's total.

## Requirements

### Requirement: Scale on demand
While the bottle is pressed the scale SHALL be shown, and SHALL be hidden again on release, fading over 300 ms each way. With two bottles, pressing either SHALL show it.

#### Scenario: Hold
- **WHEN** the bottle is pressed and held at a total of 750 ml
- **THEN** the scale appears with its marker reading "750 ml"

#### Scenario: Release
- **WHEN** the bottle is released
- **THEN** the scale fades out

#### Scenario: Nothing logged
- **WHEN** the bottle is held with nothing logged today
- **THEN** the scale appears with its marker at the bottom reading "0 ml"

### Requirement: Scale after adding
After an entry is saved by a tap or a pour, the scale SHALL be shown for 2 seconds; another add in that time SHALL restart the 2 seconds. Undo and Reset SHALL NOT show it.

#### Scenario: Tap
- **WHEN** 250 ml is added by a tap
- **THEN** the scale shows for 2 seconds and then hides

#### Scenario: Two quick adds
- **WHEN** a second add happens 1 second after the first
- **THEN** the scale stays until 2 seconds after the second

#### Scenario: Undo
- **WHEN** Undo is used after the scale has hidden
- **THEN** the scale stays hidden

### Requirement: Sharp scene while the scale shows
While the scale is shown, every part of the scene SHALL be sharp, returning afterwards to the blur the day's progress gives it.

#### Scenario: Blurred day
- **WHEN** the bottle is held at a total of 500 ml
- **THEN** the room and the bottle are sharp until release

### Requirement: Scale contents
The scale SHALL have a tick every 250 ml over 2 litres, longer at each half litre, labels at the first and second litre, and a marker at the total with the total in ml, thousands grouped as the language does. The marker SHALL move to a new total over 400 ms, or at once with reduce motion on.

#### Scenario: One bottle
- **WHEN** the scale shows at 1,250 ml in English
- **THEN** the labels read "1 L" and "2 L" and the marker sits five ticks up reading "1,250 ml"

#### Scenario: Turkish
- **WHEN** the scale shows at 1,250 ml in Turkish
- **THEN** the marker reads "1.250 ml"

### Requirement: Scale past two litres
While today's total is above 2,000 ml the scale SHALL be on the second bottle, counting from 2 litres at its bottom to 4 litres at its top with labels "3 L" and "4 L", and the marker text SHALL show the day's total. Above 4,000 ml the marker SHALL stay at the top.

#### Scenario: Second bottle
- **WHEN** the scale shows at 2,750 ml
- **THEN** it is on the second bottle with the marker three ticks up reading "2,750 ml"

#### Scenario: Exactly two litres
- **WHEN** the scale shows at 2,000 ml
- **THEN** it is on the single bottle with the marker at "2 L"

#### Scenario: Past four litres
- **WHEN** the scale shows at 4,500 ml
- **THEN** the marker is at the top of the second bottle's scale reading "4,500 ml"

### Requirement: Scale follows the bottle
The scale's lines SHALL keep their place on the bottle at every bottle size and position. When the marker's text does not fit between the bottle and the edge of the window or the orb, it SHALL be drawn inside the bottle left of the ticks, and a litre label it would cover SHALL be hidden.

#### Scenario: Small bottle
- **WHEN** the scale shows in the short arrangement
- **THEN** the ticks span the same part of the smaller bottle and no text is under the orb

#### Scenario: Second bottle near the edge
- **WHEN** the scale shows on the second bottle of a 390-wide window
- **THEN** the marker's text is inside the bottle and fully visible

### Requirement: Bottle for assistive technology
The bottle SHALL be a button labelled "Today: N ml" with the grouped total, placed first in reading order. Activating it SHALL show the scale for 2 seconds.

#### Scenario: Label
- **WHEN** a screen reader focuses the bottle at 1,250 ml in English
- **THEN** it reads "Today: 1,250 ml"

#### Scenario: Activate
- **WHEN** the bottle is activated by a screen reader or keyboard
- **THEN** the scale shows for 2 seconds

### Requirement: Marker at the water surface
The scale's marker SHALL sit at the height of the water surface of the bottle that carries it, with 0 at the bottle's floor.

#### Scenario: At rest
- **WHEN** the scale shows at 750 ml
- **THEN** the marker's line is level with the water surface

#### Scenario: Empty
- **WHEN** the scale shows at 0 ml
- **THEN** the marker is at the bottle's floor
