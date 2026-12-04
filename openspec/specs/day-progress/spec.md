# day-progress Specification

## Purpose

Defines how the app shows progress without numbers or goals: the scene clears as the day's total grows, a second bottle and bubbles answer larger totals, and a counter shows how many days have been logged.

## Requirements

### Requirement: Blur follows today's total
The scene's blur SHALL be 18 × max(0, 1 − today's total in ml ÷ 2000), where today's total is the sum of the entries whose day is the current local day, and SHALL change over 400 ms.

#### Scenario: Nothing logged today
- **WHEN** today has no entries
- **THEN** the blur is 18

#### Scenario: Partway
- **WHEN** today's total is 750 ml
- **THEN** the blur is 11.25

#### Scenario: Two litres
- **WHEN** today's total reaches 2,000 ml
- **THEN** the scene is sharp

#### Scenario: Undo
- **WHEN** a 250 ml entry is undone at a total of 750 ml
- **THEN** the blur returns to the level for 500 ml

### Requirement: New day
At local midnight, and when the app returns to the foreground on a later day, the scene SHALL show the new day's total, starting again with one blurred bottle when the new day has no entries.

#### Scenario: Midnight with the app open
- **WHEN** the app is open at a total of 1,500 ml and local midnight passes
- **THEN** the blur returns to 18

#### Scenario: Opened the next morning
- **WHEN** the app is opened the day after 2,500 ml was logged
- **THEN** one blurred bottle is shown

### Requirement: Day count
The day counter SHALL show the number of distinct local days that have at least one entry, SHALL be hidden while that number is 0, and SHALL never reset.

#### Scenario: First entry ever
- **WHEN** the first entry ever is logged
- **THEN** the day counter appears showing 1

#### Scenario: Second glass the same day
- **WHEN** another entry is logged on a day that already has one
- **THEN** the count does not change

#### Scenario: A missed day
- **WHEN** entries exist on Monday and Wednesday but not Tuesday
- **THEN** the count is 2

#### Scenario: New day before the first glass
- **WHEN** a new day starts and nothing is logged yet
- **THEN** the counter keeps yesterday's number

#### Scenario: Undo of a day's only entry
- **WHEN** the only entry of today is undone
- **THEN** the count goes back down by one

### Requirement: First glass of the day
When an entry is the first of its day, the orb and the day counter SHALL glow: fading in over 200 ms, holding 1 second and fading out over 600 ms.

#### Scenario: First glass
- **WHEN** the first entry of a day is logged
- **THEN** the counter ticks up and both the counter and the orb glow once

#### Scenario: Later glass
- **WHEN** a second entry is logged the same day
- **THEN** nothing glows

### Requirement: Second bottle
While today's total is above 2,000 ml the scene SHALL show two bottles: the first 84 left of centre and the second 84 right of centre, both at 0.72 of the single bottle's size and standing on the floor, with the room and the first bottle sharp and the second bottle's blur at 18 × max(0, 1 − (total − 2000) ÷ 2000). There SHALL never be more than two bottles.

#### Scenario: Passing two litres
- **WHEN** a log takes the total from 1,750 ml to 2,000 ml and the next to 2,250 ml
- **THEN** one sharp bottle is shown at 2,000 ml, and at 2,250 ml the first bottle moves left while a second, blurred bottle slides in from the right

#### Scenario: Second bottle clears
- **WHEN** the total is 3,000 ml
- **THEN** the second bottle's blur is 9

#### Scenario: Past four litres
- **WHEN** the total is 4,500 ml
- **THEN** two sharp bottles are shown and no third

#### Scenario: Undo back to two litres
- **WHEN** an entry is undone and the total falls from 2,250 ml to 2,000 ml
- **THEN** the second bottle leaves to the right and the first returns to the centre at full size

#### Scenario: Short window
- **WHEN** the total is 2,500 ml in a short window
- **THEN** both bottles are shown inside the bottle's area at 0.72 of the single bottle's size there

### Requirement: Bubbles
After each log, every bottle that is sharp at the new total SHALL play once: five bubbles rising through its water and fading, and one ripple of its water surface. The effect SHALL be the same size at every total.

#### Scenario: The log that reaches two litres
- **WHEN** a log takes the total to exactly 2,000 ml
- **THEN** bubbles rise in the bottle

#### Scenario: Below two litres
- **WHEN** a log takes the total to 1,500 ml
- **THEN** no bubbles play

#### Scenario: Between two and four litres
- **WHEN** a log takes the total to 3,000 ml
- **THEN** bubbles play in the first bottle only

#### Scenario: Past four litres
- **WHEN** a log takes the total to 4,250 ml
- **THEN** bubbles play in both bottles

#### Scenario: Undo
- **WHEN** an entry is undone
- **THEN** no bubbles play

### Requirement: Reduced motion
With the system's reduce-motion setting on, the app SHALL play no bubbles or ripple, SHALL change between one and two bottles with a cross-fade, and SHALL fade blur changes and the glow without movement.

#### Scenario: Log at three litres with reduced motion
- **WHEN** reduce motion is on and a log takes the total to 3,000 ml
- **THEN** no bubbles play

#### Scenario: Passing two litres with reduced motion
- **WHEN** reduce motion is on and the total passes 2,000 ml
- **THEN** the two-bottle scene fades in with no sliding

### Requirement: Bottle fills with the total
The bottle's water level SHALL follow today's total: no water at 0 ml and the full drawn level at 2,000 ml, in proportion between. While two bottles show, the first SHALL be full and the second SHALL fill in the same way from 2,000 to 4,000 ml. The level SHALL move to a new total over 700 ms, and while pouring SHALL follow today's total plus the amount poured so far. The surface SHALL carry two waves moving in opposite directions, still with reduce motion on.

#### Scenario: Empty day
- **WHEN** today has no entries
- **THEN** the bottle has no water

#### Scenario: One litre
- **WHEN** today's total is 1,000 ml
- **THEN** the water stands halfway between the bottle's floor and its full level

#### Scenario: Second bottle
- **WHEN** today's total is 2,500 ml
- **THEN** the first bottle is full and the second is a quarter full

#### Scenario: Pouring
- **WHEN** 200 ml has been poured so far at a total of 500 ml
- **THEN** the bottle shows the level for 700 ml

#### Scenario: Cancelled pour
- **WHEN** that pour is cancelled
- **THEN** the level returns to the one for 500 ml

#### Scenario: Still bubbles
- **WHEN** the water is low
- **THEN** only the still bubbles below the surface are drawn
