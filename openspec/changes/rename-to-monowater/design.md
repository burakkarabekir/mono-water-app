# Design

## Context

The name and ID each live in one place per platform: `appId` in `gradle.properties` and the manifest label on Android; `PRODUCT_BUNDLE_IDENTIFIER`, `PRODUCT_NAME` and `CFBundleDisplayName` on iOS.

## Decisions

- The Kotlin package, the Gradle group and the application ID are all `com.bksd.mono.water`, and the repository is `mono-water-app`. The working name is removed from code, file names and documents, and the repository starts from one commit.
- Drop `$(TEAM_ID)` from the iOS bundle ID so both platforms share one ID.

## Risks

- The privacy policy is already published under the old name; it is regenerated and republished with the new one.
