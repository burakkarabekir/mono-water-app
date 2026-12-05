# Decisions: rename-to-monowater

Decided with Burak on 2026-12-04. Closes the name and ID left open in `add-app-shell` (D4, D5) and `add-release` (D1).

## Summary

The app is called MonoWater everywhere a user sees a name, and its ID is `com.bksd.mono.water`. "Mono" is the family prefix Burak wants for later apps.

## Decisions

### D1 - Name
- **Question**: What is the app called in the stores?
- **Decision**: MonoWater.
- **Alternatives**: Water (generic, taken); Two Litres; Berrak and other single Turkish words (taken); Kendi Water; iWater, MyWater, MagicWater, AuraWater (taken or crowded).
- **Why**: Burak's choice. No app or trademark of that name was found on the App Store, Google Play, WIPO's Global Brand Database or TMview on 2026-12-04. That is a name search, not legal clearance.

### D2 - Name under the icon
- **Question**: Does the home screen say Water or MonoWater?
- **Decision**: MonoWater.
- **Alternatives**: Water.
- **Why**: Burak's choice; one name everywhere.

### D3 - Application ID
- **Question**: Keep the working ID or choose the final one before the first upload?
- **Decision**: `com.bksd.mono.water` on both platforms.
- **Alternatives**: `com.bksd.monowater`; keeping the working ID.
- **Why**: Burak's choice: the family name is its own segment, so later apps sit beside it under `com.bksd.mono`. Nothing is uploaded yet, so the change is free now and impossible later.

## Assumptions

- The store title carries a descriptor: "MonoWater: Water Tracker" and "MonoWater: Su Takibi". Burak has not confirmed the descriptor.
- The Kotlin package and Gradle group are `com.bksd.mono.water` too, and the repository is `mono-water-app`, started with one commit and no earlier history (Burak, 2026-12-04).
- The iOS bundle ID no longer has the team ID appended to it. That suffix came from the project template and would have made the two platforms' IDs differ.
