# Spec Delta

## Purpose

Defines how the app's single screen looks and lays itself out: the bottle scene, the orb, the hint ring, the day counter and the feedback line, in light and dark and across window sizes. Behaviour is added by later changes.

## ADDED Requirements

### Requirement: Screen contents at first launch
The screen SHALL show the bottle scene behind everything, the orb, the hint ring around the orb and an empty feedback line under it, and SHALL NOT show the day counter.

#### Scenario: First launch
- **WHEN** the app is opened with nothing ever logged
- **THEN** the scene, the orb with its hint ring and an empty feedback line are visible and no day counter is shown

### Requirement: Match to the reference artboards
In a 390 × 844 window the screen SHALL match `First-Launch.dc.html` in light mode and `First-Launch-Dark.dc.html` in dark mode in position, size, colour and type of every part.

#### Scenario: Light reference frame
- **WHEN** the screen is shown at 390 × 844 in light mode
- **THEN** the orb is 156 across, centred horizontally, with its lower edge 56 above the bottom of the frame, and the bottle's cap top is at y = 112

#### Scenario: Dark reference frame
- **WHEN** the screen is shown at 390 × 844 in dark mode
- **THEN** every part uses the graphite values of the dark artboard

### Requirement: Bottle scene
The scene SHALL show the wall, light beam, floor, floor shadow and the bottle with its water, highlights, seven bubbles and closed cap, blurred as one image at radius 18 with no hard edge at the screen's border.

#### Scenario: Blurred scene
- **WHEN** the screen is shown on a device that supports blur
- **THEN** the whole scene is blurred at radius 18 and the blur reaches the screen edges without a visible border

#### Scenario: Device without blur
- **WHEN** the screen is shown on Android 8 to 11
- **THEN** the scene is shown sharp

### Requirement: Orb
The orb SHALL show a white ring, a frosted inner circle half filled with water, the amount "250" with "ml" under it, an up arrow at the top and a down arrow at the bottom.

#### Scenario: Orb at rest
- **WHEN** the screen is shown
- **THEN** the orb shows 250 ml with the water at half height and both arrows visible

#### Scenario: Touching the orb
- **WHEN** the orb or an arrow is tapped, dragged or held
- **THEN** nothing changes

### Requirement: Hint ring
The hint ring SHALL show its text on a circle inside the orb's band, spaced to close the circle exactly, and SHALL turn clockwise once every 30 seconds.

#### Scenario: Ring closes
- **WHEN** the hint ring is shown in English or in Turkish
- **THEN** the text fills the whole circle with even spacing and no gap or overlap where it ends

#### Scenario: Reduced motion
- **WHEN** the system's reduce-motion setting is on
- **THEN** the hint ring is shown but does not turn

### Requirement: Day counter appearance
The day counter SHALL be a 44 frosted circle at the top end of the screen showing a number, and SHALL keep its circle size for numbers of up to three digits.

#### Scenario: Counter with a count
- **WHEN** the day counter is rendered with the count 12
- **THEN** it shows "12" centred in a 44 circle in the top end corner of the content area

### Requirement: Feedback line
The feedback line SHALL keep its height of 20 under the orb when it has no text.

#### Scenario: Empty line
- **WHEN** the feedback line is empty
- **THEN** the orb sits at the same position as when the line has text

### Requirement: Fixed-size controls
The orb, the day counter and the content paddings SHALL keep their designed sizes in every window size.

#### Scenario: Small window
- **WHEN** the window is smaller than 390 × 844
- **THEN** the orb is still 156 across

### Requirement: Tall arrangement
In a window tall enough for the bottle above the orb, the screen SHALL centre the bottle horizontally above the orb, never larger than drawn, and SHALL shrink it uniformly only as far as needed to keep 16 between its base and the orb.

#### Scenario: Taller phone
- **WHEN** the window is 412 × 915
- **THEN** the bottle is at its drawn size, centred, and the orb keeps its distance from the bottom

#### Scenario: Slightly shorter phone
- **WHEN** the window is 360 × 740
- **THEN** the bottle is smaller than drawn and its base is 16 above the orb

### Requirement: Short arrangement
In a window too short for the tall arrangement, the screen SHALL place the orb with its feedback line at the end side and the bottle in the remaining space at the start side, scaled to fit, with the whole orb visible.

#### Scenario: Landscape phone
- **WHEN** the window is 844 × 390
- **THEN** the bottle is on the left, the orb on the right, and neither overlaps the other

#### Scenario: Flip cover screen
- **WHEN** the window is about 300 × 310
- **THEN** the whole orb is visible and the bottle is visible beside it

### Requirement: Wide arrangement
In a wide window the screen SHALL keep the tall arrangement centred, SHALL NOT enlarge the bottle beyond its drawn size, and SHALL extend the wall and floor to fill the window.

#### Scenario: Unfolded phone
- **WHEN** the window is 840 × 900
- **THEN** the bottle and orb are centred at their drawn sizes and the wall and floor reach every edge

### Requirement: System insets
The day counter SHALL stay clear of the status bar and any display cutout, and the feedback line SHALL stay clear of the system navigation area.

#### Scenario: Phone with a cutout
- **WHEN** the screen is shown on a phone with a display cutout at the top
- **THEN** the day counter's position is below the cutout and the status bar
