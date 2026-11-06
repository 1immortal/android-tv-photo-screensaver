# Test evidence — android-tv-photo-screensaver 1.0.0

Date: 2026-11-06 (Asia/Jerusalem)

## Automated
- `./gradlew testDebugUnitTest` — **12 tests, 0 failures, 0 errors**
  - ManifestParserTest (4)
  - SlideshowPlaylistTest (4)
  - BitmapDecoderTest (2)
  - PhotoLibraryStatusTest / Robolectric (2)
- `./gradlew lintDebug` — BUILD SUCCESSFUL
- `./gradlew assembleRelease` + lintVitalRelease — BUILD SUCCESSFUL
- `apksigner verify` — signed release APK verified

## Not verified
- Physical TCL 65C6K install/runtime
- Android TV emulator UI (skipped; known slow API34 emulator without KVM/GMS)
- SAF/USB document provider on target TV
- System Dream picker UI listing this app on Google TV/TCL

Robolectric covers library empty/internal import status only — **not** a substitute for TV device testing.
