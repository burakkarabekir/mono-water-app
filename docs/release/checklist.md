# Release checklist

What only Burak can do is marked **(Burak)**. Nothing here has been run against a store yet.

## Once, before the first upload

1. Done: the name is MonoWater and the ID is `com.bksd.mono.water` (`appId` in `gradle.properties`, `PRODUCT_BUNDLE_IDENTIFIER` in `iosApp/Configuration/Config.xcconfig`). The ID cannot change after the first upload. **(Burak)** Create the app in App Store Connect early: that is what reserves the name there.
2. Done: the privacy policy is at https://burakkarabekir.github.io/water-legal/ (Turkish under `/tr/`). Both stores take this address. The app itself does not link it yet, which Google Play asks for.
3. **(Burak)** Android upload key: create a keystore, keep it and its passwords outside the repo, and add four repository secrets on GitHub: `KEYSTORE_BASE64` (the keystore file, base64), `KEYSTORE_STORE_PASSWORD`, `KEYSTORE_KEY_ALIAS`, `KEYSTORE_KEY_PASSWORD`. For a local signed build, copy `keystore.properties.example` to `keystore.properties` and fill it in; both it and `*.jks` are ignored by git.
4. **(Burak)** Google Play: create the app, upload the first AAB by hand (the Play API cannot create an app), then add a service account with release rights and store its JSON as the secret `PLAY_SERVICE_ACCOUNT_JSON`. Without that secret the workflow still builds the signed AAB and keeps it as a build artifact.
5. **(Burak)** Apple: set `TEAM_ID` in `Config.xcconfig`, create the app in App Store Connect, and create an Xcode Cloud workflow named "Release" that starts on tags beginning with `v` and distributes to TestFlight. Xcode Cloud runs `iosApp/ci_scripts/ci_post_clone.sh`, which fetches bksd and installs Java. At least one real device must be registered in the developer portal or the archive fails (learned on Lumen).
6. **(Burak)** Fill both stores' forms from `docs/release/store-listing.md` and `docs/release/privacy-labels.md`, and add screenshots.

## Every release

1. Set the version in three places to the same value: `version` in `gradle.properties`, `MARKETING_VERSION` in `Config.xcconfig`, and the tag. The Android version code is derived from it (0.1.0 is 100, 1.2.3 is 10203).
2. If bksd changed, update `bksd.ref` to the bksd commit this release builds against. That commit must be pushed.
3. Run every gate in `AGENTS.md`.
4. **(Burak)** Merge `develop` into `main`, tag `v<version>` on `main` and push the tag. The Android workflow refuses a tag that is not on `main` or does not match the version.
5. Android: the workflow uploads the AAB to the Play internal track as a draft. iOS: Xcode Cloud delivers to TestFlight.
6. **(Burak)** Promote the builds in the two consoles.

## Versions

0.x builds go to the internal track and TestFlight only. The public launch is 1.0.0.
