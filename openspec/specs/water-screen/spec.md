# water-screen Specification

## Purpose

Defines how the app's single screen looks and lays itself out: the bottle scene, the orb, the hint ring, the day counter and the feedback line, in light and dark and across window sizes. Behaviour is added by later changes.

## Requirements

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
The scene SHALL show the wall, light beam, floor, and one or two bottles, each with its floor shadow, water, highlights, seven still bubbles and its cap, closed except around a pour. The room and each bottle SHALL be blurred at the level the day's progress gives them, or sharp around a pour and while the total scale shows, with no hard edge at the screen's border.

#### Scenario: Blurred scene
- **WHEN** the screen is shown with nothing logged today on a device that supports blur
- **THEN** the whole scene is blurred at radius 18 and the blur reaches the screen edges without a visible border

#### Scenario: Device without blur
- **WHEN** the screen is shown on Android 8 to 11
- **THEN** the scene is shown sharp

#### Scenario: Two bottles in dark
- **WHEN** two bottles are shown in dark mode
- **THEN** both use the graphite bottle at the same positions as in light

#### Scenario: Scale showing
- **WHEN** the total scale is shown
- **THEN** the scene is sharp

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

### Requirement: Day counter appearance
The day counter SHALL be a 44 frosted circle at the top end of the screen showing a number, and SHALL keep its circle size for numbers of up to three digits. While glowing it SHALL show a halo and a soft glow in the theme's glow colour around the circle. While inviting the person to turn reminders on, its content SHALL slide between the count and a bell in a 10-second loop, always in the same direction, or show the bell steadily with reduced motion, and it SHALL act as a button.

#### Scenario: Counter with a count
- **WHEN** the day counter is rendered with the count 12
- **THEN** it shows "12" centred in a 44 circle in the top end corner of the content area

#### Scenario: Glowing counter
- **WHEN** the day counter glows
- **THEN** a halo and a soft glow surround the circle and the circle keeps its size and position

#### Scenario: Reminder prompt
- **WHEN** the counter is inviting the person to turn reminders on
- **THEN** it shows the count for about 4.5 seconds, slides to a bell, and slides on to the count again

#### Scenario: Prompt with reduced motion
- **WHEN** reduce motion is on and the counter is inviting
- **THEN** it shows the bell without sliding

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

### Requirement: Large text
With the system text size increased, the text inside the orb SHALL grow by at most 1.3 times and the day counter's number by at most 1.15 times, staying inside their circles, and the feedback line SHALL grow with the setting without being cut off. The orb, the counter and their positions SHALL NOT change.

#### Scenario: Text size doubled
- **WHEN** the system text size is set to twice the default
- **THEN** "500 ml" still fits inside the orb's inner circle, a three-digit count fits in the counter, and the feedback line's text is larger and fully visible

#### Scenario: Default text size
- **WHEN** the system text size is the default
- **THEN** nothing differs from the designed sizes

### Requirement: Text contrast
Every text on the screen SHALL have a contrast of at least 4.5:1 against what is behind it, in both themes. The 1.8 seconds of the first-glass glow are excepted for the feedback text, whose lowest measured point there is 4.4:1.

#### Scenario: Undo on the floor
- **WHEN** "Undo" is shown in the light theme
- **THEN** its colour is #083F56

#### Scenario: Secondary text
- **WHEN** the feedback line or a scale label is shown in the light theme
- **THEN** its colour is #23434F

### Requirement: Screen reader labels
The day counter SHALL read "1 day logged" for one day and "N days logged" otherwise in English. The orb SHALL offer "Increase by 50 ml" and "Decrease by 50 ml" as actions of its own.

#### Scenario: One day
- **WHEN** the day count is 1
- **THEN** the counter reads "1 day logged"

#### Scenario: Orb actions
- **WHEN** a screen reader lists the orb's actions at 250 ml
- **THEN** it offers "Increase by 50 ml" and "Decrease by 50 ml", and using the first selects 300 ml

### Requirement: Keyboard operation
The bottle, the day counter while it prompts, the orb, both arrows and Undo SHALL take keyboard focus, SHALL show a ring while focused, and SHALL act on Enter or Space as they do on a tap.

#### Scenario: Add from the keyboard
- **WHEN** the orb has focus and Enter is pressed
- **THEN** the selected amount is logged

#### Scenario: Focus ring
- **WHEN** the orb has keyboard focus
- **THEN** a ring is drawn around it, and it is gone when focus leaves

### Requirement: Orb water
The orb's water SHALL have a wavy surface made of two waves moving in opposite directions, the front one every 3.2 seconds and the back one every 4.6 seconds. Its level SHALL follow the shown amount over 700 ms, or over 120 ms while pouring. While the orb is dragged or poured the water SHALL rock between -2.5 and 2.5 degrees every 2.2 seconds, and after a drag or pour is released or an arrow is pressed it SHALL slosh once over 1.4 seconds. At the Reset stop there SHALL be no water.

#### Scenario: At rest
- **WHEN** the orb rests at 250 ml
- **THEN** the water is half high with waves moving along its surface

#### Scenario: Arrow press
- **WHEN** the up arrow is pressed
- **THEN** the level rises and the water sloshes once

#### Scenario: Tap
- **WHEN** the orb is tapped to add
- **THEN** the water does not slosh

#### Scenario: Pouring
- **WHEN** a pour is running
- **THEN** the water rocks and its level follows the count

#### Scenario: Reduced motion
- **WHEN** the system's reduce-motion setting is on
- **THEN** the waves do not move and the water neither rocks nor sloshes, and the level still changes

#### Scenario: Reset stop
- **WHEN** the orb is at the Reset stop
- **THEN** no water and no waves are drawn

### Requirement: Scene without system blur
On a system that cannot blur, the room and the bottles SHALL still rest soft at the day's blur and turn sharp and soft again over 400 ms, by cross-fading a sharp drawing with a softened one. A sharp scene and a finished day SHALL be drawn exactly as on a system that can blur.

#### Scenario: Resting on Android 11
- **WHEN** the app rests with no water logged on Android 11
- **THEN** the bottle and the room are soft, as on Android 12

#### Scenario: Adding on Android 11
- **WHEN** water is added on Android 11
- **THEN** the scene turns sharp, shows the scale, and turns soft again at the new total's blur

#### Scenario: Sharp scene
- **WHEN** the scene is sharp
- **THEN** it is drawn the same with and without system blur

#### Scenario: Finished day
- **WHEN** today's total is 2 litres or more
- **THEN** the first bottle and the room are drawn the same with and without system blur

### Requirement: Tabletop arrangement
While a folding phone is half open with its hinge lying across the screen, the screen SHALL centre the bottle in the half above the hinge, scaled to fit with its foot 16 above the hinge, and SHALL centre the orb with its feedback line in the half below the hinge. When either half is too small, or the hinge runs from top to bottom, the screen SHALL use its other arrangements.

#### Scenario: Half-folded on a table
- **WHEN** an 841 × 673 window has a half-open hinge at 336
- **THEN** the bottle stands above the hinge and the orb is below it, both centred

#### Scenario: Flattened again
- **WHEN** the phone is opened flat
- **THEN** the screen returns to the arrangement for its window size

#### Scenario: Book posture
- **WHEN** the phone is half open with its hinge running from top to bottom
- **THEN** the arrangement does not change

#### Scenario: Hinge near an edge
- **WHEN** the half below the hinge cannot hold the orb and its feedback line
- **THEN** the hinge is ignored

### Requirement: Privacy policy link
The screen SHALL show an info icon in the top-left corner, at the height of the day counter, in every arrangement. Activating it by tap, keyboard or screen reader SHALL open the privacy policy in the system browser: `https://burakkarabekir.github.io/water-legal/tr/` when the app runs in Turkish, `https://burakkarabekir.github.io/water-legal/` otherwise. A screen reader SHALL read it as "Privacy policy", a button.

#### Scenario: Tap the icon
- **WHEN** the info icon is tapped with the app in English
- **THEN** `https://burakkarabekir.github.io/water-legal/` is opened

#### Scenario: Screen reader
- **WHEN** a screen reader reaches the icon
- **THEN** it reads "Privacy policy" and offers a click action

#### Scenario: Placement
- **WHEN** the screen is shown at 390 × 844
- **THEN** the icon's 44 target sits at the start padding, at the same top as the day counter
