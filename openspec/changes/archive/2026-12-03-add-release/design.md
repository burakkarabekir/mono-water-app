# Design

## Context

The app builds against bksd through a composite build on `../bksd`, so any CI has to fetch bksd next to it.

## Goals / Non-Goals

- Goal: everything for a release that does not need Burak's accounts or secrets, and a checklist for what does.
- Non-goal: uploading, or creating keys.

## Decisions

- **Version.** `version` in `gradle.properties` is the source. `settings.gradle.kts` passes it and the derived code to bksd's convention plugin through the catalog's `projectVersionName` and `projectVersionCode`. iOS repeats it in `Config.xcconfig`; the release workflow fails when the tag, `gradle.properties` and `Config.xcconfig` disagree.
- **Signing.** `androidApp/build.gradle.kts` creates the `release` signing config only when `keystore.properties` exists, so a release bundle still builds unsigned without it. The file and keystores are ignored by git.
- **bksd in CI.** `bksd.ref` holds a bksd commit. Both workflows and the Xcode Cloud script check bksd out at that commit beside the app.
- **Tag guard.** The Android workflow stops unless the tag is on `main`, matches the version, and a keystore secret exists.
- **Icon.** `docs/app-icon/make_icon.py` writes an SVG from the bottle's geometry and light palette; the PNGs are rendered from it. Android uses an adaptive icon whose foreground is the full picture; iOS uses one 1024 image.

## Risks / Trade-offs

- The workflows and the Xcode Cloud script have never run; they are checked only as far as a local build and a YAML parse go.
- The version is written in two files. The workflow's check is the guard.
