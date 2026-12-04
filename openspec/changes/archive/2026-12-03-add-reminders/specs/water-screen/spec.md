# Spec Delta

## MODIFIED Requirements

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
