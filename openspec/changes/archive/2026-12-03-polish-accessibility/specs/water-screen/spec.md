# Spec Delta

## ADDED Requirements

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
