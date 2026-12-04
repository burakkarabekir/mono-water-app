# Spec Delta

## ADDED Requirements

### Requirement: Tabletop arrangement
While a folding phone is half open with its hinge lying across the screen, the screen SHALL centre the bottle in the half above the hinge, scaled to fit with its foot 16 above the hinge, and SHALL centre the orb with its feedback line in the half below the hinge. When either half is too small, or the hinge runs from top to bottom, the screen SHALL use its other arrangements.

#### Scenario: Half-folded on a table
- **WHEN** an 841 × 673 window has a half-open hinge at 336
- **THEN** the bottle stands above the hinge and the orb is below it, both centred

#### Scenario: Flattened again
- **WHEN** the phone is opened flat
- **THEN** the screen returns to the arrangement for its window size

#### Scenario: Book posture
- **WHEN** the phone is half open with its hinge running from top to bottom
- **THEN** the arrangement does not change

#### Scenario: Hinge near an edge
- **WHEN** the half below the hinge cannot hold the orb and its feedback line
- **THEN** the hinge is ignored
