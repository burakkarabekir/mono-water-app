# Spec Delta

## MODIFIED Requirements

### Requirement: Bottle scene
The scene SHALL show the wall, light beam, floor, and one or two bottles, each with its floor shadow, water, highlights, seven still bubbles and closed cap. The room and each bottle SHALL be blurred at the level the day's progress gives them, with no hard edge at the screen's border.

#### Scenario: Blurred scene
- **WHEN** the screen is shown with nothing logged today on a device that supports blur
- **THEN** the whole scene is blurred at radius 18 and the blur reaches the screen edges without a visible border

#### Scenario: Device without blur
- **WHEN** the screen is shown on Android 8 to 11
- **THEN** the scene is shown sharp

#### Scenario: Two bottles in dark
- **WHEN** two bottles are shown in dark mode
- **THEN** both use the graphite bottle at the same positions as in light

### Requirement: Day counter appearance
The day counter SHALL be a 44 frosted circle at the top end of the screen showing a number, and SHALL keep its circle size for numbers of up to three digits. While glowing it SHALL show a halo and a soft glow in the theme's glow colour around the circle.

#### Scenario: Counter with a count
- **WHEN** the day counter is rendered with the count 12
- **THEN** it shows "12" centred in a 44 circle in the top end corner of the content area

#### Scenario: Glowing counter
- **WHEN** the day counter glows
- **THEN** a halo and a soft glow surround the circle and the circle keeps its size and position
