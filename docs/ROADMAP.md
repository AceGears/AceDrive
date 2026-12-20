# Roadmap and status

Legend: **Done** = built and compiled in CI. **Device-tested** is recorded separately, because
compiling is not validation. As of 0.1.0 nothing has been run on a physical device or in a
vehicle by the authors of this document.

## Phase 1 — Research and architecture: done

- Feasibility assessment and compatibility matrix (`docs/FEASIBILITY.md`)
- Architecture and development standards (`docs/ARCHITECTURE.md`, `CLAUDE.md`)
- Supported Android versions: 8.0 (API 26) to 15 (API 35)

## Phase 2 — Core application: done (0.1.0), not yet device-tested

- Project framework, modules, DI, CI pipeline producing APK and AAB
- Dashboard: clock, GPS speed gauge, driving mode, device battery, favourites
- App library with discovery, search, categories, favourites, hide, capability badges
- Driving-state detection and safety policy with unit tests
- Design system and twelve themes (first pass: palette, shape, card material, backdrop, gauge,
  type family, motion timing)
- Settings with persistence: theme, auto day/night, reduced motion, high contrast, haptics, text
  size, speed unit, reset

Not yet in Phase 2: user-editable dashboard layouts (resize, reorder, add, remove widgets),
multiple layout presets, settings search.

## Phase 3 — Core integrations

1. Now-playing widget and transport controls for any app (notification access)
2. Navigation hand-off: destination search field, home/work/favourites, provider choice
3. Own local audio player (Media3): library scan, queue, playlists, equaliser
4. Messaging read-aloud and voice reply; favourite contacts and dialling
5. Car detection (Bluetooth device, USB, charging) to drive automatic start

## Phase 4 — Advanced functionality

OBD-II (ELM327) with gauges and trouble codes; trip recording with Room, CSV/JSON export; voice
commands (push-to-talk first, wake word optional); automation rules editor; split-screen launch
where the OS supports it.

## Phase 5 — Visual refinement

Per-theme icon sets and widget variants, bundled typefaces, transition choreography, sunrise/sunset
based day/night switching, colour-blind-safe status colours, screen-reader pass, user-adjustable
accent/radius/transparency.

## Phase 6 — Optimisation and security

Macrobenchmark and baseline profiles, frame-time and memory profiling on a low-end head unit,
R8 shrinking with verified keep rules, adaptive performance profiles, encrypted backup/export,
optional biometric lock, threat review of OBD and Bluetooth pairing.

## Phase 7 — Release

Regression suite, signed release, user and developer guides, Play listing decision (phone/tablet
only; see feasibility for why Android Auto and AAOS distribution is limited).

## Known limitations in 0.1.0

- Indoors there is no GPS speed, so the app shows "Unknown" mode and keeps restrictions on.
- Video apps that declare no category to Android and are not in the known list are not locked.
- Locking applies only to launches from AceDrive; it cannot stop apps opened another way.
- Automatic day/night uses fixed hours (07:00 to 19:00), not sunrise and sunset.
- Themes share one icon set and system fonts.
- English only.
- The release AAB is unsigned and unshrunk.

## Items in the specification that cannot be delivered as written

See `docs/FEASIBILITY.md` for reasons.

- Projecting AceDrive to a car's built-in screen over USB or wireless (only Android Auto can).
- Unrestricted third-party app display inside Android Auto or Android Automotive OS.
- Embedding other apps' screens inside AceDrive panels.
- Tyre pressure and most EV battery data over generic OBD-II.
- Live traffic without a third-party service and its key or account.
- Guaranteed library browsing of streaming apps that only allow approved clients.
