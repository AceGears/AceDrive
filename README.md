# AceDrive

An independent Android in-car companion: dashboard, app library and (in later phases) media,
navigation hand-off, communication, OBD-II and automation. It runs on Android phones, tablets and
Android-based head units. It is **not** Android Auto and does not project onto Android Auto head
units; see [docs/FEASIBILITY.md](docs/FEASIBILITY.md) for exactly what is and is not possible.

## Status

Version 0.1.0 — Phase 1 (research and architecture) and the Phase 2 core. What works today:

- Dashboard: clock, GPS speed gauge, driving mode, device battery, favourite apps.
- App library: discovery of installed apps, search, category filters, favourites, hide/unhide,
  capability badges, and locking of video, game and browser apps unless parked.
- Driving-state detection that defaults to restricted when movement cannot be confirmed.
- Twelve themes with distinct materials, shapes, type, motion and gauge designs.
- Settings that persist: theme, automatic day/night, reduced motion, high contrast, haptics,
  text size, speed unit, reset.

Everything else in the specification is planned, not built. See [docs/ROADMAP.md](docs/ROADMAP.md).

## Build

Requirements: JDK 17 and the Android SDK (API 35). Android Studio installs both.

```
./gradlew :core:domain:test        # unit tests
./gradlew :app:assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:bundleRelease       # app/build/outputs/bundle/release/app-release.aab (unsigned)
```

Every push to `main` is built by GitHub Actions. The newest successful build is published on the
repository's Releases page as the `latest` pre-release.

## Install

1. Download `AceDrive-debug.apk` from the `latest` release on the device.
2. Allow installs from that source when Android asks, then open the file.
3. Open AceDrive and allow location when prompted (optional; without it the app stays in
   restricted mode and shows no speed).

The release bundle is unsigned. Publishing to Google Play needs your own signing key.

## Documentation

- [docs/FEASIBILITY.md](docs/FEASIBILITY.md) — platform assessment and compatibility matrix
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — modules, data flow, safety model
- [docs/ROADMAP.md](docs/ROADMAP.md) — phases, what is done, known limitations
- [CLAUDE.md](CLAUDE.md) — working rules for AI-assisted development
