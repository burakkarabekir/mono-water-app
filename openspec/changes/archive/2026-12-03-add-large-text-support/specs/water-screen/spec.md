# Spec Delta

## ADDED Requirements

### Requirement: Large text
With the system text size increased, the text inside the orb SHALL grow by at most 1.3 times and the day counter's number by at most 1.15 times, staying inside their circles, and the feedback line SHALL grow with the setting without being cut off. The orb, the counter and their positions SHALL NOT change.

#### Scenario: Text size doubled
- **WHEN** the system text size is set to twice the default
- **THEN** "500 ml" still fits inside the orb's inner circle, a three-digit count fits in the counter, and the feedback line's text is larger and fully visible

#### Scenario: Default text size
- **WHEN** the system text size is the default
- **THEN** nothing differs from the designed sizes
