# Tasks

## 1. Icon

- [x] 1.1 Draw the icon from the bottle and render both sizes; verify by looking at them
- [x] 1.2 Add the Android adaptive icon and the iOS asset catalog; verify the Android package names the icon and the iOS app builds

## 2. Version and signing

- [x] 2.1 Read the version and application ID from `gradle.properties` and derive the version code; verify the package reports 0.1.0 and 100
- [x] 2.2 Sign the release from `keystore.properties`; verify a bundle builds unsigned without it and signed with a throwaway key

## 3. Pipeline

- [x] 3.1 Add `bksd.ref`, the CI workflow and the Android release workflow; verify both files parse
- [x] 3.2 Add the Xcode Cloud post-clone script; verify it is executable

## 4. Store texts

- [x] 4.1 Write the listing, privacy policy, privacy-label answers and checklist; verify the privacy claims against the merged manifest

## 5. Close

- [x] 5.1 Run all gates and `openspec validate add-release --strict`
