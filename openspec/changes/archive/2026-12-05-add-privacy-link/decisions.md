# Decisions: add-privacy-link

Burak asked on 2026-12-05 to add the privacy policy link in the app; Google Play asks for one inside the app as well as in the console. The brief and the handoff have no link, so its place was asked.

## Summary

A small info icon in the top-left corner, mirroring the day counter, opens the privacy policy in the system browser: the Turkish page when the app runs in Turkish, the English page otherwise. Same on Android and iOS.

## Decisions

### D1 - Where the link lives
- **Question**: Where does the privacy policy link go on a screen with no menu?
- **Decision**: A quiet "i" icon in the top-left corner, at the day counter's height.
- **Alternatives**: A "Privacy" text link in the same corner; a launcher shortcut only.
- **Why**: Burak's choice: always visible and easy for reviewers to find, with little visual weight.
- **Depends on**: -

### Assumptions (Claude's)

- The icon is a 20 glyph (circle and "i") in the secondary text colour inside a 44 touch target, with no glass behind it.
- The screen reader reads it as "Privacy policy" / "Gizlilik politikası", a button.
- The link opens through the system's URI handler (Compose `LocalUriHandler`): the default browser on Android, Safari on iOS.

## Facts

- Policy pages: https://burakkarabekir.github.io/water-legal/ and https://burakkarabekir.github.io/water-legal/tr/ - source: `docs/release/store-listing.md`, the Play listing
- The app has no INTERNET permission; opening a URL hands it to another app and needs none - source: Android intent model

## Out of scope

- The App Store Connect privacy policy URL field, which Burak fills when the app is created there.

## Deferred

- Burak's look at the icon on a device - settle before: release
