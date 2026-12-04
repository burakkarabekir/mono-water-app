# Spec Delta

## MODIFIED Requirements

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
