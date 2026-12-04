# Spec Delta

## ADDED Requirements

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
