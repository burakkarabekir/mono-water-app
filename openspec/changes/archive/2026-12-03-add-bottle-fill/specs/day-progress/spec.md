# Spec Delta

## ADDED Requirements

### Requirement: Bottle fills with the total
The bottle's water level SHALL follow today's total: no water at 0 ml and the full drawn level at 2,000 ml, in proportion between. While two bottles show, the first SHALL be full and the second SHALL fill in the same way from 2,000 to 4,000 ml. The level SHALL move to a new total over 700 ms, and while pouring SHALL follow today's total plus the amount poured so far. The surface SHALL carry two waves moving in opposite directions, still with reduce motion on.

#### Scenario: Empty day
- **WHEN** today has no entries
- **THEN** the bottle has no water

#### Scenario: One litre
- **WHEN** today's total is 1,000 ml
- **THEN** the water stands halfway between the bottle's floor and its full level

#### Scenario: Second bottle
- **WHEN** today's total is 2,500 ml
- **THEN** the first bottle is full and the second is a quarter full

#### Scenario: Pouring
- **WHEN** 200 ml has been poured so far at a total of 500 ml
- **THEN** the bottle shows the level for 700 ml

#### Scenario: Cancelled pour
- **WHEN** that pour is cancelled
- **THEN** the level returns to the one for 500 ml

#### Scenario: Still bubbles
- **WHEN** the water is low
- **THEN** only the still bubbles below the surface are drawn
