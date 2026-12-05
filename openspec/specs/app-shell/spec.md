# app-shell Specification

## Purpose

Defines what the installed water app is before any feature: the platforms and versions it runs on, its identity, its languages, how it picks light or dark, and what a cold start shows.

## Requirements

### Requirement: Supported platforms
The app SHALL install and run on Android 8 (API 26) and later and on iOS 16 and later.

#### Scenario: Oldest supported Android
- **WHEN** the app is installed on a phone running Android 8
- **THEN** it installs and opens the water screen

#### Scenario: Oldest supported iOS
- **WHEN** the app is installed on an iPhone running iOS 16
- **THEN** it installs and opens the water screen

### Requirement: App identity
The app SHALL be installed under the ID `com.bksd.mono.water` on both platforms and SHALL show the name "MonoWater" under its own icon, a picture of the bottle.

#### Scenario: Installed app
- **WHEN** the app is installed
- **THEN** the launcher or home screen shows it as "MonoWater" with the bottle icon

### Requirement: Cold start
The app SHALL show the water screen as its first and only screen, with no splash content, onboarding, sign-in or permission prompt before it.

#### Scenario: First start
- **WHEN** the app is opened for the first time
- **THEN** the water screen is the first thing shown and nothing asks for input or permission

### Requirement: Theme follows the system
The app SHALL use its light theme when the system is in light mode and its graphite dark theme when the system is in dark mode, and SHALL offer no switch of its own.

#### Scenario: System in dark mode
- **WHEN** the system is in dark mode and the app is opened
- **THEN** the screen uses the graphite theme

#### Scenario: System setting changes while open
- **WHEN** the system switches between light and dark while the app is open
- **THEN** the screen switches to the matching theme

### Requirement: Languages
The app SHALL show its text in Turkish when the device language is Turkish and in English for every other device language.

#### Scenario: Turkish device
- **WHEN** the device language is Turkish
- **THEN** the hint ring reads `DOKUN EKLE · KAYDIR AYARLA · BASILI TUT DOLDUR ·`

#### Scenario: Other language
- **WHEN** the device language is German
- **THEN** the hint ring reads `TAP TO ADD · SWIPE TO ADJUST · HOLD TO POUR ·`

### Requirement: Orientation and resizing
The app SHALL follow the device's orientation and SHALL fill whatever window the system gives it, including split-screen windows and both screens of a folding phone.

#### Scenario: Rotated phone
- **WHEN** the phone is turned to landscape with rotation allowed
- **THEN** the app rotates and lays the screen out for the new window size

#### Scenario: Phone unfolded
- **WHEN** a folding phone is unfolded while the app is open
- **THEN** the app fills the inner screen and stays on the water screen
