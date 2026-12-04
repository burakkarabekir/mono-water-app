# touch-feedback Specification

## Purpose

Defines the haptic the app gives for each gesture, so logging can be felt as well as seen, within what the phone and the system's settings allow.

## Requirements

### Requirement: Tick per step while swiping
While the amount is being dragged, the app SHALL give one light tick each time the amount changes by a step.

#### Scenario: Two steps
- **WHEN** the amount is dragged from 250 ml to 350 ml
- **THEN** two ticks are given

#### Scenario: At the limit
- **WHEN** the drag continues past 500 ml
- **THEN** no further ticks are given

#### Scenario: Arrows
- **WHEN** an arrow is tapped
- **THEN** no tick is given

### Requirement: Firm tap on a tap log
A log by tap SHALL give one firm tap once the entry is saved, unless it is the first entry of its day.

#### Scenario: Second glass
- **WHEN** a second entry of the day is logged by tap
- **THEN** one firm tap is given

#### Scenario: Save fails
- **WHEN** a tap cannot be saved
- **THEN** no tap is given

### Requirement: First glass of the day
The first entry of a day, by tap or by pour, SHALL give two soft taps about 120 ms apart and no firm tap.

#### Scenario: First glass by tap
- **WHEN** the first entry of a day is logged by tap
- **THEN** two soft taps are given and no firm tap

#### Scenario: First glass by pour
- **WHEN** the first entry of a day is logged by a pour
- **THEN** two soft taps are given after the hum stops

### Requirement: Hum while pouring
While a pour is counting up, the app SHALL play a soft continuous hum on phones that support it, stopping it at release, at cancel and when the pour reaches 500 ml. On phones that do not support it the app SHALL give nothing in its place.

#### Scenario: Pour and release
- **WHEN** a pour runs for one second and is released
- **THEN** the hum runs for that time and stops at release

#### Scenario: Pour reaches the limit
- **WHEN** a pour reaches 500 ml and is still held
- **THEN** the hum has stopped

#### Scenario: Unsupported phone
- **WHEN** a pour runs on a phone that cannot vibrate softly
- **THEN** no vibration is given

### Requirement: System setting
The app SHALL give no haptics when the person has turned touch feedback off in the system's settings, and SHALL have no haptics switch of its own.

#### Scenario: Touch feedback off
- **WHEN** system touch feedback is off and the orb is tapped
- **THEN** the entry is logged with no vibration
