# Spec Delta

## ADDED Requirements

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
