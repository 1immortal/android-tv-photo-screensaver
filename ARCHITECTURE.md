# Architecture

## Components
- `PhotoDreamService` — official `DreamService` slideshow surface.
- `SettingsActivity` — D-pad settings (sources, interval, scale, language, system dream picker intent).
- `PrefsRepository` — persistent config (SharedPreferences).
- `PhotoSource` — resolves URI list from:
  1. App-private imported files (`filesDir/photos`)
  2. SAF tree/document URI with persistable read permission
  3. Optional explicit HTTP(S) manifest URL (one URL per line or simple JSON array)
- `SlideshowController` — interval, shuffle, next/prev, error skip
- `BitmapDecoder` — subsample large bitmaps to screen size

## Permissions
Only what is required for Dream + optional network for HTTP manifest. No MANAGE_EXTERNAL_STORAGE, no accessibility.

## Google Photos gap
Library API post-2025 is app-created only. Picker is one-shot selection requiring companion OAuth (not TV device scopes). Not implemented as a fake "connect".
