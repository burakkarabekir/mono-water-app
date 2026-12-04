# Spec Delta

## ADDED Requirements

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
