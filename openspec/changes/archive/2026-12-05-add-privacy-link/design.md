# Design

## Context

The screen has one control cluster at the bottom (orb, feedback line) and the day counter at the top right. The top-left corner is empty in the tall, short and tabletop arrangements.

## Approach

- `WaterLayout` gains `privacyTopLeft`: start padding (or start inset plus margin) and the counter's top, in all three arrangements.
- `InfoIcon` draws the glyph like `BellIcon`, in the secondary text colour.
- `PrivacyButton` is the 44 target: `focusRing`, `clickable` with `Role.Button`, label from `privacy_policy`, and opens `privacy_policy_url` with `LocalUriHandler`. The URL is a string resource so `values-tr` carries the Turkish page.
- Opening a URL is a UI side effect with no state, so it stays in the composable and does not pass through `WaterIntent`.

## Risks

- The icon sits over the blurred wall; the secondary colour was measured at 4.9:1 or more there in light and is lighter in dark.
