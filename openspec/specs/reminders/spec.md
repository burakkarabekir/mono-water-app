# reminders Specification

## Purpose

Defines the app's optional daily reminder: how a person opts in, when a reminder is sent and when it is not, what it says, and what its buttons do.

## Requirements

### Requirement: Opt-in prompt
After the first entry ever, the day counter SHALL invite the person to turn reminders on for up to 7 days, and SHALL stop inviting for good once they answer or the 7 days pass. The app SHALL never ask at launch or with a sheet, and SHALL never ask twice.

#### Scenario: After the first entry
- **WHEN** the first entry ever is logged
- **THEN** the day counter starts alternating with a bell

#### Scenario: Answered yes
- **WHEN** the bell is tapped and the system's permission is granted
- **THEN** reminders are on and the counter shows only the count

#### Scenario: Answered no
- **WHEN** the bell is tapped and the system's permission is refused
- **THEN** reminders stay off, the counter shows only the count, and the app does not ask again

#### Scenario: No system permission exists
- **WHEN** the bell is tapped on a phone whose system needs no notification permission
- **THEN** reminders are on without a system dialog

#### Scenario: Never answered
- **WHEN** 7 days pass without the bell being tapped
- **THEN** the counter shows only the count and reminders stay off

### Requirement: One reminder a day at the usual time
With reminders on, the app SHALL send at most one reminder per local day, at the median time of day of the person's first entry over their last 14 logged days, or at 10:00 while fewer than three such days exist.

#### Scenario: Usual time
- **WHEN** the first entries of the last five logged days were at 08:10, 08:20, 08:30, 09:00 and 11:00
- **THEN** reminders are planned for 08:30

#### Scenario: Little history
- **WHEN** only two days have entries
- **THEN** reminders are planned for 10:00

### Requirement: No reminder on a logged day
A day that already has an entry before its reminder time SHALL get no reminder.

#### Scenario: Logged in the morning
- **WHEN** an entry is logged at 07:00 and the usual time is 08:30
- **THEN** no reminder is sent that day and the next is planned for tomorrow

### Requirement: Fewer when unanswered
Reminders that go unanswered SHALL thin out: three on consecutive days, then three at three-day intervals, then weekly. Logging an entry or opening the app SHALL start again at daily. Reminders SHALL never become more frequent than daily.

#### Scenario: Ignored for a while
- **WHEN** the app is not opened and no reminder is answered
- **THEN** reminders arrive on days 1, 2 and 3, then on days 6, 9 and 12, then weekly

#### Scenario: Back after a break
- **WHEN** the person logs an entry after ignoring five reminders
- **THEN** the next reminders are daily again from tomorrow

### Requirement: Reminder content and actions
A reminder SHALL show one of several short friendly titles in the device language, an "Add N ml" action with the usual amount and a "Later" action. "Add" SHALL save an entry of that amount without opening the app; "Later" SHALL dismiss the reminder and send nothing more that day. Tapping the reminder itself SHALL open the app.

#### Scenario: Add from the notification
- **WHEN** "Add 250 ml" is tapped on a reminder
- **THEN** a 250 ml entry is saved, the app does not open, and the next launch shows the updated scene and count

#### Scenario: Later
- **WHEN** "Later" is tapped
- **THEN** the reminder disappears and no other reminder arrives that day

#### Scenario: Turkish
- **WHEN** the device language is Turkish
- **THEN** the reminder's title and actions are in Turkish

### Requirement: Reminders off
With reminders off, the app SHALL keep no reminder scheduled.

#### Scenario: Refused
- **WHEN** the person refuses the permission
- **THEN** no reminder is ever sent
