# Decisions: polish-accessibility

Burak asked on 2026-12-03 to continue the polish step. This change is its screen-reader, keyboard and contrast part. Nothing here was asked; the handoff (section 10) says what to do and tells the builder to measure the colours on a device.

## Summary

Contrast was measured on the Android emulator in both themes and three light-theme values that fell below 4.5:1 are darkened. The day label gets a singular form, the orb gains increase and decrease actions, and every control can be reached and operated from a keyboard with a visible focus ring.

## Decisions

### D1 - Colours below 4.5:1
- **Question**: Which colours change, and to what?
- **Decision**: Light theme only. Secondary text `#2F5566` becomes `#23434F`. Text drawn in the accent (Undo) uses a new text accent `#083F56`; the accent itself (`#0E6F94`) stays for lines and shapes. Dark theme is unchanged.
- **Alternatives**: Leave the handoff's estimates; lighten the floor and the orb's shadow instead.
- **Why**: Measured worst cases were Undo 3.55 (3.12 during the first-glass glow), "1 L" on the water 3.96, feedback text 4.10 during the glow. With the new values every measured text is at least 4.9 at rest. A first pair (`#284B5A`, `#094B66`) was tried and still measured 4.37 on "1 L", so both went one step darker. During the 1.8-second first-glass glow the feedback text dips to 4.4 at its lowest point; accepted.
- **Depends on**: -

### Assumptions (Claude's)

- "1 day logged" in English; Turkish needs no singular form.
- The focus ring is 2 wide in the accent, drawn only while a control has keyboard focus.
- The orb's increase and decrease actions are offered to screen readers in addition to the arrow buttons.

## Facts

- Method: emulator captures at 1080 × 2400 in light and dark; for each text, the pixels around the glyphs were compared with the text colour and the 2nd-percentile ratio taken as the worst case - source: this change's design.md
- Dark theme, worst measured text: orb digits over full water 4.56 (large text, needs 3) - source: same
- The app already exposes: bottle, day counter, orb, increase, decrease, in that order; the hint ring and scene are hidden - source: `uiautomator dump` on the emulator

## Out of scope

- A TalkBack or VoiceOver session on a real device, which Claude cannot run.

## Deferred

- Burak's check of the two darkened colours against the canvas - settle before: release
- A spoken pass with TalkBack and VoiceOver - settle before: release
