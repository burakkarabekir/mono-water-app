# pouring Specification

## Purpose

Defines what a pour looks like: the scene clears completely while water is being poured, and the bottle's cap comes off and goes back on around it.

## Requirements

### Requirement: Sharp scene while pouring
From the moment a pour starts until the cap is back on, every part of the scene SHALL be sharp, and the scene SHALL return to the blur its day's progress gives it afterwards, each change taking 400 ms. When the pour saved an entry, the scene SHALL stay sharp until the total scale it shows has hidden.

#### Scenario: Pour starts on a blurred day
- **WHEN** a pour starts with 500 ml logged today
- **THEN** the room and the bottle become sharp

#### Scenario: After the pour
- **WHEN** a 200 ml pour is released, the cap has closed and the total scale has hidden
- **THEN** the scene returns to the blur for the new total

#### Scenario: Two bottles
- **WHEN** a pour starts while a blurred second bottle is showing
- **THEN** both bottles and the room are sharp

### Requirement: Cap comes off
When a pour starts, the cap SHALL rise by 12 while its ridges slide sideways over 420 ms, and 430 ms after the start SHALL lift off to the upper right, tilted, over 360 ms.

#### Scenario: Long pour
- **WHEN** a pour has been running for one second
- **THEN** the cap is off the bottle, up and to the right, tilted

### Requirement: Cap goes back on
When the touch ends with the cap off, the cap SHALL return above the mouth over 360 ms and then screw down over 420 ms, and the scene SHALL stay sharp for at least 800 ms after the release. When the touch ends while the cap is only raised, it SHALL screw down directly over 420 ms and the scene SHALL stay sharp for at least 430 ms. When the release saved an entry, the total scale SHALL keep the scene sharp until 2 seconds after the save.

#### Scenario: Release after a long pour
- **WHEN** a pour is released with the cap off
- **THEN** the cap returns and closes, and the blur comes back when the total scale hides, 2 seconds after the release

#### Scenario: Quick release
- **WHEN** a pour is released 200 ms after it started
- **THEN** the cap closes directly, and the blur comes back when the total scale hides

#### Scenario: Released at nothing
- **WHEN** a pour is released at 0 ml
- **THEN** nothing is logged and the cap still closes

#### Scenario: Cancelled pour
- **WHEN** the system cancels the touch during a pour
- **THEN** the cap closes and the blur returns 800 ms after the cancel when the cap was off, or 430 ms after when it was only raised

### Requirement: Newest bottle's cap
With two bottles showing, the cap that moves SHALL be the second bottle's, and the first bottle's cap SHALL stay closed.

#### Scenario: Pour with two bottles
- **WHEN** a pour starts at a total of 2,500 ml
- **THEN** only the second bottle's cap comes off

### Requirement: Cap with reduced motion
With the system's reduce-motion setting on, the cap SHALL fade out when a pour starts and fade back in at release instead of moving, with the scene sharp for the same lengths of time.

#### Scenario: Pour with reduced motion
- **WHEN** reduce motion is on and a pour starts
- **THEN** the cap fades away without rising or tilting
