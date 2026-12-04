# Tasks

## 1. Blur fallback

- [x] 1.1 Add `LocalNativeBlur`, `LowResolution`, `fadeLayer` and `Blurred`; move the room drawing to `RoomBackdrop`; verify the app builds
- [x] 1.2 Give `BottleScene` the day's blur and a sharp flag; verify existing screenshots do not change
- [x] 1.3 Verify UI tests: a sharp scene and a finished day match with and without native blur
- [x] 1.4 Verify on the Android 11 emulator: soft at rest, sharp on add and on hold, frame times
- [x] 1.5 Run all gates and `openspec validate add-blur-fallback --strict`
